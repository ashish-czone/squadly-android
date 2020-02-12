package me.neargroup.squadly.views.activities.account_handling_screens

import android.Manifest
import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.Intent
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.util.Log
import android.widget.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import android.provider.MediaStore
import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import me.neargroup.squadly.R
import me.neargroup.squadly.listeners.OnPicUploadListener
import me.neargroup.squadly.response_models.FileUploadResponse
import me.neargroup.squadly.utils.AppConstants.CAMERA_PERMISSIONS_RESULT
import me.neargroup.squadly.utils.AppConstants.CAMERA_REQUEST_CODE
import me.neargroup.squadly.utils.AppConstants.GALLERY_PERMISSIONS_RESULT
import me.neargroup.squadly.utils.AppConstants.GALLERY_REQUEST_CODE
import me.neargroup.squadly.utils.AppConstants.PARTNER
import me.neargroup.squadly.views.activities.BaseActivity
import me.neargroup.squadly.views.activities.pair_un_pair_screens.UnPairActivity
import com.theartofdev.edmodo.cropper.CropImage
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.*
import me.neargroup.squadly.adapters.ProfilePicsGridTempAdapter
import me.neargroup.squadly.utils.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.*
import java.lang.Exception
import kotlin.collections.ArrayList

@Suppress("DEPRECATION")
class EditYourProfileActivity : BaseActivity(), OnPicUploadListener {


    private var imageUri: Uri? = null

    private lateinit var bottomSheetDialog: BottomSheetDialog

    private var user: UserResponseModel? = null

    private var images: MutableList<String> = mutableListOf()

    private var permissions: ArrayList<String> = arrayListOf()
    private lateinit var permissionsToRequest: ArrayList<String>
    private var permissionsRejected: ArrayList<String> = arrayListOf()

    private var selectedImageIndex: Int = 0
    private var imageUploadKey: String = ""
    private var isEdited = false

    private lateinit var mAdapter: ProfilePicsGridTempAdapter

    @SuppressLint("InflateParams")
    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_your_profile_screen)
        user = appPreferences.getUser()
        handlingResponse()
        input_name.setText(user!!.userDetails.name)
        input_dob.setText(user!!.userDetails.age.toString())
        input_work.setText(user!!.userDetails.work?.jobProfile)
        input_company.setText(user!!.userDetails.work?.companyName)
        input_school.setText(user!!.userDetails.college?.collegeName)
        input_about.setText(user!!.userDetails.aboutMe)

        appPreferences.onPartnerFetched { partner ->
            Utils.showProfilePic(
                partner_image,
                partner.userDetails.profilePic,
                partner.userDetails.gender,
                partner.userDetails.updatedAt
            )
            partner_name.text = partner.userDetails.firstName
        }

        partner_name.setOnClickListener {
            val intent = Intent(this, ViewProfileOfPartnerActivity::class.java)
            intent.putExtra("selectedUserType", PARTNER)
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


        images.addAll(user!!.userDetails.images)
        mAdapter = ProfilePicsGridTempAdapter(
            this,
            images,
            user!!.userDetails.gender!!,
            this
        )
        val itemMoveCallback = ItemMoveCallback(mAdapter)
        val itemTouchHelper = ItemTouchHelper(itemMoveCallback)

        rv_my_grid.adapter = mAdapter
        val mLayoutManager = GridLayoutManager(this, 2, GridLayoutManager.HORIZONTAL, false)
        mLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (position == 0) 2 else 1
            }

        }
        rv_my_grid.layoutManager = mLayoutManager
        itemTouchHelper.attachToRecyclerView(rv_my_grid)


        /*val width = Resources.getSystem().displayMetrics.widthPixels
        val pixels = applicationContext.resources.getDimension(R.dimen._10sdp)
        val x = (width - pixels) / 2*/
        /*profilePicWrapper.layoutParams.height = x.toInt()

        Utils.showProfilePic(
            image_selector,
            images[0],
            user?.userDetails?.gender,
            user?.userDetails?.updatedAt
        )*/
        toolbar_edit_profile.setNavigationOnClickListener {
            //NavUtils.navigateUpFromSameTask(this)
            onBackPressed()
        }


//        editProfile()
    }

    private fun checkForEdit() = if (isEdited)
        true else (input_work.checkWithET(user?.userDetails?.work?.jobProfile)
            || input_company.checkWithET(user?.userDetails?.work?.companyName)
            || input_school.checkWithET(user?.userDetails?.college?.collegeName)
            || input_about.checkWithET(user?.userDetails?.aboutMe))


//    fun updateImageRecyclerView(){
//        val data = images
//        for (position in 0..3){
//            val holder = rv_my_grid.findViewHolderForAdapterPosition(position) as ProfilePicsGridAdapter.MyViewHolder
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

        apiViewModel.modelResponse.observe(this, Observer { modelResponse ->
            apiViewModel.hideProgressDialog()
            if (modelResponse.success) {
                if (modelResponse.data is FileUploadResponse)
                    showUploadResult(modelResponse.data as FileUploadResponse)
                else if (modelResponse.data is UserResponseModel)
                    showResult(modelResponse.data as UserResponseModel)
            } else if (modelResponse.error) {
                if (modelResponse.data is FileUploadResponse)
                    showUploadResult(modelResponse.data as FileUploadResponse)
                else {
                    modelResponse.errorMessage?.showToastLong(this@EditYourProfileActivity)
                    finish()
                }
            }
        })
    }

    override fun onBackPressed() {
        if (checkForEdit())
            editProfile()
        else {
            fireStoreViewModel.firebaseAnalytics("Edit_Profile_Dismiss")
            super.onBackPressed()
        }
    }

    override fun onImageSelection(imageView: ImageView, position: Int) {
        selectedImageIndex = position
        bottomSheetDialog.show()
    }

    override fun removeImage(position: Int) {
        isEdited = true
        images.removeAt(position)
        mAdapter.imagesList = images
        mAdapter.notifyDataSetChanged()
    }

    override fun onImageDrag() {
        isEdited = true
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

    /*@Throws(IOException::class)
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
            imageFileName, *//* prefix *//*
            ".jpg", *//* suffix *//*
            storageDir      *//* directory *//*
        )
        // Save a file: path for using again
        cameraFilePath = "file://" + image.absolutePath
        return image
    }*/

    private fun captureFromCamera() {
        try {
            imageUri = null
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            /*val imageFile = File(
                Environment.getExternalStorageDirectory().toString(),
                "image${(System.currentTimeMillis().toString())}.jpg"
            )*/
            
            val imageFile = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) File(
                getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "image${(System.currentTimeMillis().toString())}.jpg"
            )
            else File(
                Environment.getExternalStorageDirectory().toString(),
                "image${(System.currentTimeMillis().toString())}.jpg"
            )

            imageUri = FileProvider.getUriForFile(
                applicationContext,
                "$packageName.fileProvider",
                imageFile
            )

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
            when {
                data != null && requestCode == GALLERY_REQUEST_CODE -> {
                    CropImage.activity(data.data).setAspectRatio(1, 1).start(this)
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
                imageUri != null && requestCode == CAMERA_REQUEST_CODE -> {
                    CropImage.activity(imageUri).setAspectRatio(1, 1).start(this)
                    /* imageViewSelected.setImageURI(Uri.parse(cameraFilePath))
                     fileUpload(Uri.parse(cameraFilePath!!))*/
                }

                requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE -> {
                    val result = CropImage.getActivityResult(data).uri
                    fileUpload(result)
                }

            }

    }

    private fun getRealPathFromURI(contentURI: Uri): String? {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val id = DocumentsContract.getDocumentId(contentURI)
            val inputStream = contentResolver.openInputStream(contentURI)

            val file = File("${cacheDir.absolutePath}/$id")
            writeToCache(inputStream, file)
            return file.absolutePath
        } else {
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
    }

    private fun writeToCache(inputStream: InputStream?, file: File) {
        var out: OutputStream? = null
        try {
            out = FileOutputStream(file)
            val buf = ByteArray(1024)
            var len = inputStream?.read(buf)
            while (len!! > 0) {
                out.write(buf, 0, len)
                len = inputStream?.read(buf)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            try {
                out?.close()
                inputStream?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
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
        apiViewModel.showProgressDialog(this)
        Log.i("payload", editProfileRequest.toString())
        apiViewModel.editProfile(editProfileRequest)
    }

    private fun fileUpload(imagePath: Uri) {

        val realPath: String? = getRealPathFromURI(imagePath)
        val file = File(realPath!!)// initialize file here

        val filePart: MultipartBody.Part = MultipartBody.Part.createFormData(
            "file", file.name, RequestBody.create(
                MediaType.parse("*/*"), file
            )
        )
        val bucket: RequestBody = RequestBody.create(MultipartBody.FORM, "ng-image")

        /*imageUploadKey = if (selectedImageIndex == 0)
            "profile_" + user?.userDetails?._id
        else*/
        imageUploadKey =
            "profile_" + user?.userDetails?._id + "_" + System.currentTimeMillis().toString()

        val key = RequestBody.create(MultipartBody.FORM, imageUploadKey)
        apiViewModel.showProgressDialog(this)
        apiViewModel.fileUpload(filePart, bucket, key)
    }

    private fun showUploadResult(fileUploadResponse: FileUploadResponse) {
        // Log.d("response_file_upload",json.toString())
        if (fileUploadResponse.success!!) {
            "File Uploaded".showToastLong(this)
            isEdited = true
            if (selectedImageIndex == 0) {
                if (images.isEmpty()) {
                    images.add(imageUploadKey)
                } else {
                    images[0] = imageUploadKey
                }
                /*Utils.showProfilePic(
                    imageViewSelected,
                    imageUploadKey,
                    user!!.userDetails.gender
                )*/
            } else {
                //val holder = rv_my_grid.findViewHolderForAdapterPosition(selectedImageIndex - 1) as ProfilePicsGridAdapter.MyViewHolder
                if (selectedImageIndex < images.size)
                    images[selectedImageIndex] = imageUploadKey
                else
                    images.add(imageUploadKey)
            }
            mAdapter.imagesList = images
            mAdapter.notifyDataSetChanged()
        } else {
            fileUploadResponse.error?.showToastLong(this)
        }

    }

    private fun showResult(userResponse: UserResponseModel) {

        if (userResponse.success) {
            appPreferences.saveUser(userResponse)
            Log.d("info", userResponse.toString())
            val resultIntent = Intent()
            setResult(Activity.RESULT_OK, resultIntent)
            fireStoreViewModel.firebaseAnalytics("Edit_Profile_Success")
        } else {
            Log.d("error", userResponse.message!!)
            userResponse.error?.showToastLong(this)
            fireStoreViewModel.firebaseAnalytics("Edit_Profile_Failure")
        }
        finish()
    }

//    private fun showResult(json: JsonObject) {
//        if (result["success"].asBoolean == true) {
//
//            val user: User? = Gson().fromJson(json, User::class.java)
//            appPreferences.saveUser(user!!)
//            Log.d("info", user.toString())
//            finish()
//        } else if (result["success"].asBoolean == false) {
//            Log.d("error", result["message"].toString())
//
//
//        }
//    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }
}
