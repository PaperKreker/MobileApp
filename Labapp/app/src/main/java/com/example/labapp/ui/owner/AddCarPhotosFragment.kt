package com.example.labapp.ui.owner

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.core.content.FileProvider
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.labapp.R
import com.example.labapp.ui.home.FullScreenFragment
import com.example.labapp.ui.home.HomeActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File

class AddCarPhotosFragment : Fragment(R.layout.add_car_photos_screen), FullScreenFragment {

    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    private var cameraPhotoUri: Uri? = null

    private val pickPhotos = registerForActivityResult(PickMultipleVisualMedia(AddCarViewModel.MAX_PHOTOS)) { uris ->
        viewModel.addPhotos(uris.take(viewModel.freePhotoSlots()).map { it.toString() })
    }

    private val takePhoto = registerForActivityResult(TakePicture()) { success ->
        val uri = cameraPhotoUri ?: return@registerForActivityResult
        cameraPhotoUri = null
        if (success) {
            viewModel.addPhotos(listOf(uri.toString()))
            if (viewModel.freePhotoSlots() > 0) askForAnotherPhoto()
        } else {
            deleteCameraFile(uri)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraPhotoUri = savedInstanceState?.let { BundleCompat.getParcelable(it, KEY_CAMERA_URI, Uri::class.java) }

        view.findViewById<TextView>(R.id.toolbar_title).setText(R.string.add_photos_title)
        view.findViewById<View>(R.id.back_button).setOnClickListener { parentFragmentManager.popBackStack() }

        val adapter = CarPhotoAdapter()
        val layoutManager = GridLayoutManager(requireContext(), 2)
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int = if (position == 0) 2 else 1
        }
        val photosList = view.findViewById<RecyclerView>(R.id.add_car_photos_list)
        photosList.layoutManager = layoutManager
        photosList.adapter = adapter

        val counter = view.findViewById<TextView>(R.id.add_car_photos_counter)
        val addButton = view.findViewById<Button>(R.id.add_car_photos_add_button)
        val nextButton = view.findViewById<Button>(R.id.add_car_photos_next_button)
        val progress = view.findViewById<View>(R.id.add_car_photos_progress)

        addButton.setOnClickListener { chooseSource() }
        nextButton.setOnClickListener { viewModel.onSendClick() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.photos.collect { photos ->
                        adapter.submitList(photos)
                        counter.text = getString(R.string.add_photos_counter, photos.size, AddCarViewModel.MAX_PHOTOS)
                        addButton.isEnabled = photos.size < AddCarViewModel.MAX_PHOTOS
                        nextButton.isEnabled = photos.isNotEmpty() && !viewModel.isSending.value
                    }
                }
                launch {
                    viewModel.isSending.collect { sending ->
                        progress.visibility = if (sending) View.VISIBLE else View.GONE
                        nextButton.isEnabled = !sending && viewModel.photos.value.isNotEmpty()
                        addButton.isEnabled = !sending && viewModel.freePhotoSlots() > 0
                    }
                }
                launch {
                    viewModel.carAdded.collect {
                        (requireActivity() as HomeActivity).openScreenWithoutBack(CarAddedFragment())
                    }
                }
                launch {
                    viewModel.sendError.collect {
                        Toast.makeText(requireContext(), R.string.error_add_car, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(KEY_CAMERA_URI, cameraPhotoUri)
    }

    private fun chooseSource() {
        val sources = arrayOf(getString(R.string.add_photos_gallery), getString(R.string.add_photos_camera))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_photos_source_title)
            .setItems(sources) { _, which ->
                if (which == 0) openGallery() else openCamera()
            }
            .show()
    }

    private fun openGallery() {
        pickPhotos.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
    }

    private fun openCamera() {
        val uri = createCameraPhotoUri()
        cameraPhotoUri = uri
        takePhoto.launch(uri)
    }

    private fun askForAnotherPhoto() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_photos_more_title)
            .setPositiveButton(R.string.add_photos_more_yes) { _, _ -> openCamera() }
            .setNegativeButton(R.string.add_photos_more_no, null)
            .show()
    }

    private fun createCameraPhotoUri(): Uri {
        val folder = File(requireContext().cacheDir, CAMERA_FOLDER).apply { mkdirs() }
        val file = File(folder, "car_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
    }

    private fun deleteCameraFile(uri: Uri) {
        requireContext().contentResolver.delete(uri, null, null)
    }

    private companion object {
        const val CAMERA_FOLDER = "car_photos"
        const val KEY_CAMERA_URI = "camera_photo_uri"
    }
}
