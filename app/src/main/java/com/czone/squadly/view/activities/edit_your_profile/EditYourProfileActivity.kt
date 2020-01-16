package com.czone.squadly.view.activities.edit_your_profile

import android.Manifest
import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.Intent
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.util.Log
import android.widget.*
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.*
import android.provider.MediaStore
import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.czone.squadly.BuildConfig
import com.czone.squadly.R
import com.czone.squadly.adapters.ProfilePicsGridAdapter
import com.czone.squadly.listeners.OnPicUploadListener
import com.czone.squadly.response_models.FileUploadResponse
import com.czone.squadly.utils.*
import com.czone.squadly.utils.AppConstants.CAMERA_PERMISSIONS_RESULT
import com.czone.squadly.utils.AppConstants.CAMERA_REQUEST_CODE
import com.czone.squadly.utils.AppConstants.GALLERY_PERMISSIONS_RESULT
import com.czone.squadly.utils.AppConstants.GALLERY_REQUEST_CODE
import com.czone.squadly.utils.AppConstants.partner
import com.czone.squadly.view.activities.BaseActivity
import com.czone.squadly.view.activities.unpair_screen.UnPairActivity
import com.czone.squadly.view.activities.view_profile_of_partner_screen.ViewProfileOfPartnerActivity
import com.squareup.picasso.Picasso
import com.theartofdev.edmodo.cropper.CropImage
import kotlinx.android.synthetic.main.cardview_row.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


class EditYourProfileActivity : BaseActivity(), OnPicUploadListener {


    private var imageUri: Uri?=null
    private lateinit var imageViewSelected: ImageView

    private lateinit var bottomSheetDialog: BottomSheetDialog

    var disposable: Disposable? = null

    private var user: UserResponseModel? = null

    private var images: MutableList<String> = mutableListOf()

    private var cameraFilePath: String? = null

    private var permissions: ArrayList<String> = arrayListOf()
    private lateinit var permissionsToRequest: ArrayList<String>
    private var permissionsRejected: ArrayList<String> = arrayListOf()

    private var selectedImageIndex: Int = 0
    private var imageUploadKey: String = ""
    private var isEdited = false

    private lateinit var mAdapter: ProfilePicsGridAdapter

    @SuppressLint("InflateParams")
    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_your_profile_screen)
        user = AppPreferences.getUser()
        handlingResponse()
        input_name.setText(user!!.userDetails.name)
        input_dob.setText(user!!.userDetails.age.toString())
        input_work.setText(user!!.userDetails.work?.jobProfile)
        input_company.setText(user!!.userDetails.work?.companyName)
        input_school.setText(user!!.userDetails.college?.collegeName)
        input_about.setText(user!!.userDetails.aboutMe)
//        Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(partner_image)

        AppPreferences.onPartnerFetched { partner ->
            Utils.showProfilePic(
                partner_image,
                "profile_" + partner.userDetails._id,
                partner.userDetails.gender
            )
            partner_name.text = partner.userDetails.name
        }

        partner_name.setOnClickListener {
            val intent = Intent(this, ViewProfileOfPartnerActivity::class.java)
            intent.putExtra("selectedUserType", partner)
            startActivity(intent)
        }

        link.setOnClickListener {
            startActivity(Intent(this, UnPairActivity::class.java))
        }

        // using BottomSheetDialog
        val dialogView = layoutInflater.inflate(R.layout.photo_menu_bottomsheet, null)
        bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(dialogView)

        bottomSheetDialog.findViewById<LinearLayout>(R.id.open_camera_btn)!!.setOnClickListener {
            bottomSheetDialog.hide()
            permissions = arrayListOf()
            permissions.add(Manifest.permission.CAMERA)
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            permissionsToRequest = findUnAskedPermissions(permissions)
            if (permissionsToRequest.size > 0) {
                requestPermissions(permissionsToRequest.toTypedArray(), CAMERA_PERMISSIONS_RESULT)
            } else {
                captureFromCamera()
            }

        }

        bottomSheetDialog.findViewById<LinearLayout>(R.id.open_gallery_button)!!.setOnClickListener {
            bottomSheetDialog.hide()
            permissions = arrayListOf()
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            permissionsToRequest = findUnAskedPermissions(permissions)
            if (permissionsToRequest.size > 0) {
                requestPermissions(permissionsToRequest.toTypedArray(), GALLERY_PERMISSIONS_RESULT)
            } else {
                pickFromGallery()
            }
        }


        image_selector.setOnClickListener {
            imageViewSelected = image_selector
            selectedImageIndex = 0
            bottomSheetDialog.show()

        }


        val stringArrayList = ArrayList<String>()
        stringArrayList.add("Item 1")
        stringArrayList.add("Item 2")
        stringArrayList.add("Item 3")
        stringArrayList.add("Item 4")
        images.addAll(user!!.userDetails.images)
        mAdapter = ProfilePicsGridAdapter(this, images, this)

        /*val callback: ItemTouchHelper.Callback = ItemMoveCallback(mAdapter)
        val touchHelper = ItemTouchHelper(callback)
        touchHelper.attachToRecyclerView(image_recycler_view)*/


        image_recycler_view.adapter = mAdapter

        val layoutManager = GridLayoutManager(applicationContext, 2)
        image_recycler_view.layoutManager = layoutManager

        val width = Resources.getSystem().displayMetrics.widthPixels
        val pixels = applicationContext.resources.getDimension(R.dimen._10sdp)
        val x = (width - pixels) / 2
        profilePicWrapper.layoutParams.height = x.toInt()


        for ((index, image) in images.withIndex()) {
            if (index == 0) {
                Utils.showProfilePic(image_selector, image, user?.userDetails?.gender)
            }
//            else if(index == 1){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector2)
//            }else if(index == 2){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector3)
//            }else if(index == 3){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector4)
//            }else if(index == 4){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector5)
//            }
        }

        toolbar_edit_profile.setNavigationOnClickListener {
            //NavUtils.navigateUpFromSameTask(this)
            onBackPressed()
        }


//        editProfile()
    }

    private fun checkForEdit(): Boolean {

        if (isEdited)
            return true
        else {
            return (input_work.checkWithET(user?.userDetails?.work?.jobProfile)
                    || input_company.checkWithET(user?.userDetails?.work?.companyName)
                    || input_school.checkWithET(user?.userDetails?.college?.collegeName)
                    || input_about.checkWithET(user?.userDetails?.aboutMe))

        }


    }

//    fun updateImageRecyclerView(){
//        val data = images
//        for (position in 0..3){
//            val holder = image_recycler_view.findViewHolderForAdapterPosition(position) as ProfilePicsGridAdapter.MyViewHolder
//            if(data.lastIndex < position){
//                Utils.showProfilePic(holder.imageHolder, data[position+1], user!!.userDetails.gender)
//            }else if(data.lastIndex == position){
//                holder.plusBtn.visibility = View.VISIBLE
//            }else{
//                holder.plusBtn.visibility = View.GONE
//            }
//        }
//    }

    private fun handlingResponse() {

        baseViewModel?.modelResponse?.observe(this, Observer { modelResponse ->
            baseViewModel?.hideProgressDialog()
            if(modelResponse.success){
                if(modelResponse.data is FileUploadResponse)
                    showUploadResult(modelResponse.data as FileUploadResponse)
                else if(modelResponse.data is UserResponseModel)
                    showResult(modelResponse.data as UserResponseModel)
            }
            else if(modelResponse.error){
                if(modelResponse.data is FileUploadResponse)
                    showUploadResult(modelResponse.data as FileUploadResponse)
                else modelResponse.errorMessage?.showToastLong(this@EditYourProfileActivity)
            }
        })
    }

    override fun onBackPressed() {
        if (checkForEdit())
            editProfile()
        else
            super.onBackPressed()
    }

    override fun onImageSelection(imageView: ImageView, position: Int) {
        imageViewSelected = imageView
        selectedImageIndex = position + 1
        bottomSheetDialog.show()
    }

    override fun removeImage(position: Int) {
        isEdited = true
        images.removeAt(position + 1)
        mAdapter.data = images
        mAdapter.notifyDataSetChanged()
    }

    //
    // Permissions
    //

    private fun findUnAskedPermissions(wanted: ArrayList<String>): ArrayList<String> {
        val result = ArrayList<String>()

        for (perm: String in wanted) {
            if (!hasPermission(perm)) {
                result.add(perm)
            }
        }

        return result
    }

    private fun hasPermission(permission: String): Boolean {
        if (canAskPermission()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED)
            }
        }
        return true
    }

    private fun canAskPermission(): Boolean {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1)
    }

    @TargetApi(Build.VERSION_CODES.M)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            CAMERA_PERMISSIONS_RESULT -> {
                for (perms in permissionsToRequest) {
                    if (!hasPermission(perms)) {
                        permissionsRejected.add(perms)
                    }
                }

                if (permissionsRejected.size > 0) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (shouldShowRequestPermissionRationale(permissionsRejected[0])) {

                            showMessageOKCancel(
                                DialogInterface.OnClickListener { _, _ ->
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        requestPermissions(
                                            permissionsRejected.toArray(
                                                arrayOfNulls<String>(permissionsRejected.size)
                                            ), CAMERA_PERMISSIONS_RESULT
                                        )
                                    }
                                })
                            return
                        }
                    }
                } else {
                    "Permission Granted".showToastLong(this)
                    captureFromCamera()
                }
            }
            GALLERY_PERMISSIONS_RESULT -> {
                for (perms in permissionsToRequest) {
                    if (!hasPermission(perms)) {
                        permissionsRejected.add(perms)
                    }
                }

                if (permissionsRejected.size > 0) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (shouldShowRequestPermissionRationale(permissionsRejected[0])) {

                            showMessageOKCancel(
                                DialogInterface.OnClickListener { _, _ ->
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        requestPermissions(
                                            permissionsRejected.toArray(
                                                arrayOfNulls<String>(permissionsRejected.size)
                                            ), GALLERY_PERMISSIONS_RESULT
                                        )
                                    }
                                })
                            return
                        }
                    }
                } else {
                    "Permission Granted".showToastLong(this)
                    pickFromGallery()
                }
            }
        }
    }

    private fun showMessageOKCancel(okListener: DialogInterface.OnClickListener) {
        AlertDialog.Builder(this)
            .setMessage("These permissions are mandatory for the application. Please allow access.")
            .setPositiveButton("OK", okListener)
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    private fun pickFromGallery() {
        //Create an Intent with action as ACTION_PICK
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        val mimeTypes = arrayOf("image/jpeg", "image/png")
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
        startActivityForResult(intent, GALLERY_REQUEST_CODE)

    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.UK).format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"
        //This is the directory in which the file will be created. This is the default location of Camera photos
        val storageDir = File(
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DCIM
            ), "Camera"
        )
        val image = File.createTempFile(
            imageFileName, /* prefix */
            ".jpg", /* suffix */
            storageDir      /* directory */
        )
        // Save a file: path for using again
        cameraFilePath = "file://" + image.absolutePath
        return image
    }

    private fun captureFromCamera() {
        try {
            imageUri = null
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            val imageFile = File(
                Environment.getExternalStorageDirectory().toString(),
                "image${(System.currentTimeMillis().toString())}.jpg"
            )
            imageUri = FileProvider.getUriForFile(applicationContext, "$packageName.fileProvider", imageFile)
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri)
            cameraIntent.putExtra("return-data", true)
            startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE)
        } catch (ex: IOException) {
            ex.printStackTrace()
        }
    }


    public override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        // Result code is RESULT_OK only if the user selects an Image
        if (resultCode == Activity.RESULT_OK)
            when  {
                data!=null && requestCode == GALLERY_REQUEST_CODE -> {
                    CropImage.activity(data.data).setAspectRatio(1,1).start(this)
                    //data.getData return the content URI for the selected Image
                   /* val selectedImage = data.data

                    val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
                    // Get the cursor
                    val cursor = contentResolver.query(selectedImage!!, filePathColumn, null, null, null)
                    // Move to first row
                    cursor!!.moveToFirst()
                    //Get the column index of MediaStore.Images.Media.DATA
                    val columnIndex = cursor.getColumnIndex(filePathColumn[0])
                    //Gets the String value in the column
                    val imgDecodableString = cursor.getString(columnIndex)

                    cursor.close()
                    // Set the Image in ImageView after decoding the String
                    imageViewSelected.setImageBitmap(BitmapFactory.decodeFile(imgDecodableString))
                    fileUpload(selectedImage)*/
                }
                imageUri!=null && requestCode == CAMERA_REQUEST_CODE -> {
                    CropImage.activity(imageUri).setAspectRatio(1,1).start(this)
                   /* imageViewSelected.setImageURI(Uri.parse(cameraFilePath))
                    fileUpload(Uri.parse(cameraFilePath!!))*/
                }

                requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE ->{
                    val result = CropImage.getActivityResult(data).uri
                    fileUpload(result)
                }

            }

    }

    private fun getRealPathFromURI(contentURI: Uri): String? {
        val result: String?
        val cursor = contentResolver.query(contentURI, null, null, null, null)
        if (cursor == null) { // Source is Dropbox or other similar local file path
            result = contentURI.path
        } else {
            cursor.moveToFirst()
            val idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
            result = cursor.getString(idx)
            cursor.close()
        }
        return result
    }

    private fun editProfile() {
        if (input_name.getTrimmedText() == "") {
            Toast.makeText(this, "Name cannot be empty!", Toast.LENGTH_LONG).show()
            return
        }
        if (input_dob.getTrimmedText() == "") {
            Toast.makeText(this, "Age cannot be empty!", Toast.LENGTH_LONG).show()
            return
        }

        val user = AppPreferences.getUser()


        val editProfileRequest: MutableMap<String, Any?> = mutableMapOf(
            "images" to images,
            "_id" to user?.userDetails?._id.toString(),
            "work" to mutableMapOf<String, Any?>(
                "job_profile" to input_work.getTrimmedText(),
                "company_name" to input_company.getTrimmedText()
            ),
            "college" to mutableMapOf<String, Any?>(
                "college_name" to input_school.getTrimmedText()
            ),
            "about_me" to input_about.getTrimmedText(),
            "height" to ""
        )
        baseViewModel?.showProgressDialog(this)
        baseViewModel?.editProfile(editProfileRequest)
        /*disposable =
            ApiService.instance.editProfile(editProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
    }

    private fun fileUpload(imagePath: Uri) {
        if (selectedImageIndex == 0) {
            imgLoaderMain.visibility = View.VISIBLE
        } else {
            val holder = image_recycler_view.findViewHolderForAdapterPosition(selectedImageIndex - 1) as ProfilePicsGridAdapter.MyViewHolder
            holder.imgLoader.visibility = View.VISIBLE
        }


        val realPath: String? = getRealPathFromURI(imagePath)
        val file = File(realPath!!)// initialize file here

        val filePart: MultipartBody.Part = MultipartBody.Part.createFormData(
            "file", file.name, RequestBody.create(
                MediaType.parse("*/*"), file
            )
        )

        val user = AppPreferences.getUser()
        val bucket: RequestBody = RequestBody.create(MultipartBody.FORM, "ng-image")
        val key: RequestBody

        if (selectedImageIndex == 0) {
            imageUploadKey = "profile_" + user?.userDetails?._id
            key = RequestBody.create(MultipartBody.FORM, imageUploadKey)
            Picasso.get().invalidate(Utils.getImageUrl(imageUploadKey))
        } else {
            imageUploadKey = "profile_" + user?.userDetails?._id + "_" + System.currentTimeMillis().toString()
            key = RequestBody.create(MultipartBody.FORM, imageUploadKey)
        }

        baseViewModel?.fileUpload(filePart, bucket, key)
        /*disposable =
            ApiService.upload().fileUpload(filePart, bucket, key)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showUploadResult(result) },
                    { error -> showUploadError(error.message) }
                )*/
    }

    private fun showUploadResult(fileUploadResponse: FileUploadResponse) {
        // Log.d("response_file_upload",json.toString())
        if (selectedImageIndex == 0) {
            imgLoaderMain.visibility = View.GONE
            if (fileUploadResponse.success!!) {
                isEdited = true
                if (images.isEmpty()) {
                    images.add(imageUploadKey)
                } else {
                    images[0] = imageUploadKey
                }
                Handler().postDelayed({
                    Utils.showProfilePic(
                        imageViewSelected,
                        imageUploadKey,
                        user!!.userDetails.gender,
                        false
                    )
                }, 7000)

                Toast.makeText(this, "File Uploaded", Toast.LENGTH_LONG).show()

            } else {

                Toast.makeText(this, fileUploadResponse.error, Toast.LENGTH_LONG).show()
            }
        } else {
            val holder =
                image_recycler_view.findViewHolderForAdapterPosition(selectedImageIndex - 1) as ProfilePicsGridAdapter.MyViewHolder
            holder.imgLoader.visibility = View.GONE
            if (fileUploadResponse.success!!) {
                isEdited = true
                images.add(imageUploadKey)
                mAdapter.data = images
                mAdapter.notifyDataSetChanged()
                Toast.makeText(this, "File Uploaded", Toast.LENGTH_LONG).show()

            } else {
                imageViewSelected.setImageBitmap(null)
                holder.image_holder.visibility = View.GONE
                holder.plusBtn.visibility = View.VISIBLE
                Toast.makeText(this, fileUploadResponse.error, Toast.LENGTH_LONG).show()
            }
        }

    }

    /*private fun showUploadError(error: String?) {
        Log.e("error", error!!)
        if (selectedImageIndex != 0) {
            val holder =
                image_recycler_view.findViewHolderForAdapterPosition(selectedImageIndex - 1) as ProfilePicsGridAdapter.MyViewHolder
            holder.imgLoader.visibility = View.GONE
            imageViewSelected.setImageBitmap(null)
            imageViewSelected.visibility = View.GONE
        } else {
            imgLoaderMain.visibility = View.GONE
        }

        Toast.makeText(this, error.toString(), Toast.LENGTH_LONG).show()
    }*/

    private fun showResult(userResponse: UserResponseModel) {

        if (userResponse.success) {
            AppPreferences.saveUser(userResponse)
            Log.d("info", userResponse.toString())
            finish()
        } else if (!userResponse.success) {
            Log.d("error", userResponse.message!!)
            userResponse.error?.showToastLong(this)

        }
    }

//    private fun showResult(json: JsonObject) {
//        if (result["success"].asBoolean == true) {
//
//            val user: User? = Gson().fromJson(json, User::class.java)
//            AppPreferences.saveUser(user!!)
//            Log.d("info", user.toString())
//            finish()
//        } else if (result["success"].asBoolean == false) {
//            Log.d("error", result["message"].toString())
//
//
//        }
//    }


    override fun onResume() {
        super.onResume()
        user = AppPreferences.getUser()
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel?.clearDisposables()
    }
}
