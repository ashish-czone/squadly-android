package com.czone.squadly

import android.Manifest
import android.annotation.TargetApi
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.app.NavUtils
import android.util.Log
import android.widget.*
import com.czone.squadly.Models.User
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.*
import kotlinx.android.synthetic.main.fragment_profile.*
import android.graphics.BitmapFactory
import android.provider.MediaStore
import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Environment.DIRECTORY_DCIM
import android.os.Environment.getExternalStoragePublicDirectory
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.Models.College
import com.czone.squadly.data.ItemMoveCallback
import com.czone.squadly.data.RecyclerViewAdapter
import com.czone.squadly.utils.Utils
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList




class EditYourProfileScreen : AppCompatActivity() {

    private val CAMERA_PERMISSIONS_RESULT: Int = 101
    private val GALLERY_PERMISSIONS_RESULT: Int = 102
    private lateinit var imageView: ImageView
    private val GALLERY_REQUEST_CODE: Int = 100
    private val CAMERA_REQUEST_CODE: Int = 200
    private lateinit var partner_name: TextView;

    private lateinit var link: ImageView;

    private lateinit var bottomSheetDialog: BottomSheetDialog
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;

    private lateinit var imageSelector:ImageView

    var disposable: Disposable? = null

    var user: User? = null

    var images: MutableList<String> = mutableListOf()

    private var cameraFilePath: String? = null

    var permissions: ArrayList<String> = arrayListOf()
    private lateinit var permissionsToRequest: ArrayList<String>
    var permissionsRejected: ArrayList<String> = arrayListOf()

    var selectedImageIndex: Int = 0
    var imageUploadKey:String = "";


    lateinit var mAdapter: RecyclerViewAdapter;

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_your_profile_screen)
        user = AppState.create().getUser()

        input_name.setText(user!!.userDetails.name)
        input_dob.setText(user!!.userDetails.age.toString())
        input_work.setText(user!!.userDetails.work?.job_profile)
        input_company.setText(user!!.userDetails.work?.company_name)
        input_school.setText(user!!.userDetails.college?.college_name)
        input_about.setText(user!!.userDetails.about_me)

        partner_name = findViewById(R.id.partner_name);
//        Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(partner_image)
        Utils.showProfilePic(partner_image, user?.partner?.userDetails?.profile_pic, user?.userDetails?.gender)
        partner_name.text = user?.partner?.userDetails?.name
        partner_name.setOnClickListener {
            var intent = Intent(this, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent);
        }

        link = findViewById(R.id.link);
        link.setOnClickListener {
            startActivity(Intent(this, UnpairScreen::class.java));
        }

        // using BottomSheetDialog
        val dialogView = layoutInflater.inflate(R.layout.photo_menu_bottomsheet, null)
        bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(dialogView)

        bottomSheetDialog.findViewById<TextView>(R.id.open_camera_btn)!!.setOnClickListener {
            permissions = arrayListOf()
            permissions.add(Manifest.permission.CAMERA);
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            permissionsToRequest = findUnAskedPermissions(permissions);
            if(permissionsToRequest.size > 0){
                requestPermissions(permissionsToRequest.toTypedArray(), CAMERA_PERMISSIONS_RESULT)
            }else{
                captureFromCamera()
            }

        }

        bottomSheetDialog.findViewById<TextView>(R.id.open_gallery_button)!!.setOnClickListener {
            permissions = arrayListOf()
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            permissionsToRequest = findUnAskedPermissions(permissions);
            if(permissionsToRequest.size > 0){
                requestPermissions(permissionsToRequest.toTypedArray(), GALLERY_PERMISSIONS_RESULT)
            }else{
                pickFromGallery()
            }
        }

        imageSelector = findViewById(R.id.image_selector)
        imageSelector.setOnClickListener {
            imageView = imageSelector
            selectedImageIndex = 0
            bottomSheetDialog.show()

        }
//        imageSelector2 = findViewById(R.id.image_selector2)
//        imageSelector2.setOnClickListener {
//            imageView = imageSelector2
//            selectedImageIndex = 1
//            bottomSheetDialog.show()
//        }
//        imageSelector3 = findViewById(R.id.image_selector3)
//        imageSelector3.setOnClickListener {
//            imageView = imageSelector3
//            selectedImageIndex = 2
//            bottomSheetDialog.show()
//        }
//        imageSelector4 = findViewById(R.id.image_selector4)
//        imageSelector4.setOnClickListener {
//            imageView = imageSelector4
//            selectedImageIndex = 3
//            bottomSheetDialog.show()
//        }
//        imageSelector5 = findViewById(R.id.image_selector5)
//        imageSelector5.setOnClickListener {
//            imageView = imageSelector5
//            selectedImageIndex = 4
//            bottomSheetDialog.show()
//        }

        var stringArrayList =  ArrayList<String>();
        stringArrayList.add("Item 1");
        stringArrayList.add("Item 2");
        stringArrayList.add("Item 3");
        stringArrayList.add("Item 4");

        mAdapter = RecyclerViewAdapter(this, stringArrayList);

        var callback: ItemTouchHelper.Callback = ItemMoveCallback(mAdapter);
        var touchHelper = ItemTouchHelper(callback);
        touchHelper.attachToRecyclerView(image_recycler_view);


        image_recycler_view.adapter = mAdapter

        images = user!!.userDetails.images
        for ((index, image) in images.withIndex()){
            if(index == 0){
                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector);
            }
//            else if(index == 1){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector2);
//            }else if(index == 2){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector3);
//            }else if(index == 3){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector4);
//            }else if(index == 4){
//                Picasso.get().load(Utils.getImageUrl(image)).into(imageSelector5);
//            }
        }

        val backBtn:LinearLayout = findViewById(R.id.EditProfileBackBtn)
        backBtn.setOnClickListener {

            //NavUtils.navigateUpFromSameTask(this)
            editProfile()

        }


//        editProfile()
    }

    override fun onBackPressed() {
        editProfile()
    }

    fun openImageSelection(imgView: ImageView, index: Int){
        imageView = imgView
        selectedImageIndex = index
        bottomSheetDialog.show()
    }

    //
    // Permissions
    //

    private fun findUnAskedPermissions(wanted: ArrayList<String> ): ArrayList<String> {
        val result = ArrayList<String>();

        for (perm:String in wanted) {
            if (!hasPermission(perm)) {
                result.add(perm);
            }
        }

        return result;
    }

    private fun hasPermission(permission: String): Boolean {
        if (canAskPermission()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED);
            }
        }
        return true;
    }

    private fun canAskPermission(): Boolean {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1);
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
                        if (shouldShowRequestPermissionRationale(permissionsRejected.get(0))) {
                            val msg =
                                "These permissions are mandatory for the application. Please allow access."
                            showMessageOKCancel(msg,
                                DialogInterface.OnClickListener { dialog, which ->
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
                    Toast.makeText(this, "Permissions garanted.", Toast.LENGTH_LONG).show()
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
                        if (shouldShowRequestPermissionRationale(permissionsRejected.get(0))) {
                            val msg =
                                "These permissions are mandatory for the application. Please allow access."
                            showMessageOKCancel(msg,
                                DialogInterface.OnClickListener { dialog, which ->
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
                    Toast.makeText(this, "Permissions garanted.", Toast.LENGTH_LONG).show()
                    pickFromGallery()
                }
            }
        }
    }

    private fun showMessageOKCancel(message: String, okListener: DialogInterface.OnClickListener) {
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("OK", okListener)
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    private fun pickFromGallery() {
        //Create an Intent with action as ACTION_PICK
        val intent = Intent(Intent.ACTION_PICK)
        // Sets the type as image/*. This ensures only components of type image are selected
        intent.type = "image/*"
        //We pass an extra array with the accepted mime types. This will ensure only components with these MIME types as targeted.
        val mimeTypes = arrayOf("image/jpeg", "image/png")
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
        // Launching the Intent
        startActivityForResult(intent, GALLERY_REQUEST_CODE)

    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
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
        cameraFilePath = "file://" + image.getAbsolutePath()
        return image
    }

    private fun captureFromCamera() {
       try {
           val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE);
           intent.putExtra(MediaStore.EXTRA_OUTPUT,
               FileProvider.getUriForFile(this,
                   BuildConfig.APPLICATION_ID + ".provider",
                   createImageFile()));
           startActivityForResult(intent, CAMERA_REQUEST_CODE);
       } catch (ex: IOException) {
           ex.printStackTrace();
       }
   }


    public override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {

        // Result code is RESULT_OK only if the user selects an Image
        if (resultCode == Activity.RESULT_OK)
            when (requestCode) {
                GALLERY_REQUEST_CODE -> {
                    //data.getData return the content URI for the selected Image
                    val selectedImage = data!!.data

                    val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
                    // Get the cursor
                    val cursor =
                        contentResolver.query(selectedImage!!, filePathColumn, null, null, null)
                    // Move to first row
                    cursor!!.moveToFirst()
                    //Get the column index of MediaStore.Images.Media.DATA
                    val columnIndex = cursor.getColumnIndex(filePathColumn[0])
                    //Gets the String value in the column
                    val imgDecodableString = cursor.getString(columnIndex)

                    cursor.close()
                    // Set the Image in ImageView after decoding the String
                    imageView.setImageBitmap(BitmapFactory.decodeFile(imgDecodableString))
                    fileUpload(selectedImage)
                }
                CAMERA_REQUEST_CODE -> {
                    imageView.setImageURI(Uri.parse(cameraFilePath));
                    fileUpload(Uri.parse(cameraFilePath!!))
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
        if(input_name.text.toString() == ""){
            Toast.makeText(this, "Name cannot be empty!", Toast.LENGTH_LONG).show()
            return
        }
        if(input_dob.text.toString() == ""){
            Toast.makeText(this, "Age cannot be empty!", Toast.LENGTH_LONG).show()
            return
        }

        val nameTxt:EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        var work_job_profile: String?
        var work_company_name: String?
        var college: MutableMap<String, Any>?
        var about_me: String?
//        var age_dob: Int?
        if(input_work.text.toString() == ""){
            work_job_profile = null
        }else{
            work_job_profile = input_work.text.toString()
        }

        if(input_company.text.toString() == ""){
            work_company_name = null
        }else{
            work_company_name = input_company.text.toString()
        }

        if(input_school.text.toString() == ""){
            college = null
        }else{
            college = mutableMapOf(
                "college_name" to input_school.text.toString()
            )
        }

        if(input_about.text.toString() == ""){
            about_me = null
        }else{
            about_me = input_about.text.toString()
        }



        val editProfileRequest:MutableMap<String, Any?> = mutableMapOf(
//            "name" to input_name.text.toString(),
            "images" to images,
            "_id" to user?.userDetails?._id.toString(),
            "work" to mutableMapOf<String, Any?>(
                "job_profile" to work_job_profile,
                "company_name" to work_company_name
            ),
            "college" to college,
            "about_me" to about_me,
            "height" to ""
//            "age" to input_dob.text.toString().toInt()
        )

        disposable =
            ApiService.instance.editProfile(editProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun fileUpload(imagePath: Uri) {

        var realPath:String? = getRealPathFromURI(imagePath)
        var file:File = File(realPath)// initialize file here

        var filePart:MultipartBody.Part = MultipartBody.Part.createFormData("file", file.getName(), RequestBody.create(
            MediaType.parse("*/*"), file)
        );

        val user = AppState.create().getUser();
        val bucket:RequestBody = RequestBody.create(MultipartBody.FORM, "ng-image")
        val key: RequestBody;

        if(selectedImageIndex == 0){
            imageUploadKey = "profile_"+user?.userDetails?._id
            key = RequestBody.create(MultipartBody.FORM, "profile_"+user?.userDetails?._id)
        }else{
            imageUploadKey = "profile_"+user?.userDetails?._id+"_" +System.currentTimeMillis().toString()
            key = RequestBody.create(MultipartBody.FORM, "profile_"+user?.userDetails?._id+"_"
                    +System.currentTimeMillis().toString()
            )
        }

        disposable =
            ApiService.upload().fileUpload(filePart, bucket, key)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showUploadResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun showUploadResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            images[selectedImageIndex] = imageUploadKey
        }else{

        }
    }

    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            Log.d("info", user.toString())
            finish()
        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            Toast.makeText(this, json["error"].toString(), Toast.LENGTH_LONG).show()

        }
    }

//    private fun showResult(json: JsonObject) {
//        if (result["success"].asBoolean == true) {
//
//            val user: User? = Gson().fromJson(json, User::class.java)
//            AppState.create().saveUser(user!!)
//            Log.d("info", user.toString())
//            finish()
//        } else if (result["success"].asBoolean == false) {
//            Log.d("error", result["message"].toString());
//
//
//        }
//    }




    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
