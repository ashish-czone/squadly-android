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
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Environment.DIRECTORY_DCIM
import android.os.Environment.getExternalStoragePublicDirectory
import android.os.SystemClock
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.Models.College
import com.czone.squadly.data.GridSpacingItemDecoration
import com.czone.squadly.data.ItemMoveCallback
import com.czone.squadly.data.RecyclerViewAdapter
import com.czone.squadly.utils.Utils
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.progressBar_cyclic
import kotlinx.android.synthetic.main.activity_login.*
import kotlinx.android.synthetic.main.activity_preferences_screen.*
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.IOException
import java.lang.Exception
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
        val partner = AppState.create().getPartner()
        Utils.showProfilePic(partner_image, partner?.userDetails?.profile_pic, partner?.userDetails?.gender)
        partner_name.text = partner?.userDetails?.name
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

        bottomSheetDialog.findViewById<LinearLayout>(R.id.open_camera_btn)!!.setOnClickListener {
            bottomSheetDialog.hide()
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

        bottomSheetDialog.findViewById<LinearLayout>(R.id.open_gallery_button)!!.setOnClickListener {
            bottomSheetDialog.hide()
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


        var stringArrayList =  ArrayList<String>();
        stringArrayList.add("Item 1");
        stringArrayList.add("Item 2");
        stringArrayList.add("Item 3");
        stringArrayList.add("Item 4");

        mAdapter = RecyclerViewAdapter(this, user!!.userDetails.images);

        var callback: ItemTouchHelper.Callback = ItemMoveCallback(mAdapter);
        var touchHelper = ItemTouchHelper(callback);
        touchHelper.attachToRecyclerView(image_recycler_view);


        image_recycler_view.adapter = mAdapter

        val layoutManager = GridLayoutManager(applicationContext, 2)
        image_recycler_view.setLayoutManager(layoutManager)

        image_recycler_view.addItemDecoration(GridSpacingItemDecoration(3, 20, false));

        val width = Resources.getSystem().getDisplayMetrics().widthPixels;
        val pixels = Utils.dpToPixels( 16f).toInt()
        val x = (width-pixels)/2
        profilePicWrapper.layoutParams.height = x

        images = user!!.userDetails.images
        for ((index, image) in images.withIndex()){
            if(index == 0){
                Utils.showProfilePic(imageSelector, image, user?.userDetails?.gender)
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
            progressBar_cyclic.visibility = View.VISIBLE

        }


//        editProfile()
    }

//    fun updateImageRecyclerView(){
//        val data = images
//        for (position in 0..3){
//            val holder = image_recycler_view.findViewHolderForAdapterPosition(position) as RecyclerViewAdapter.MyViewHolder
//            if(data.lastIndex < position){
//                Utils.showProfilePic(holder.imageHolder, data[position+1], user!!.userDetails.gender)
//            }else if(data.lastIndex == position){
//                holder.plusBtn.visibility = View.VISIBLE
//            }else{
//                holder.plusBtn.visibility = View.GONE
//            }
//        }
//    }

    override fun onBackPressed() {
        progressBar_cyclic.visibility = View.VISIBLE
        editProfile()
    }

    fun openImageSelection(imgView: ImageView, index: Int){
        imageView = imgView
        selectedImageIndex = index+1
        bottomSheetDialog.show()
    }

    fun removeImage(position: Int){
        images.removeAt(position+1)
        mAdapter.data = images
        mAdapter.notifyDataSetChanged()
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
                    Toast.makeText(this, "Permissions granted.", Toast.LENGTH_LONG).show()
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
        super.onActivityResult(requestCode, resultCode, data)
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

        val user = AppState.create().getUser();



        val editProfileRequest:MutableMap<String, Any?> = mutableMapOf(
            "images" to images,
            "_id" to user?.userDetails?._id.toString(),
            "work" to mutableMapOf<String, Any?>(
                "job_profile" to input_work.text.toString(),
                "company_name" to input_company.text.toString()
            ),
            "college" to mutableMapOf<String, Any?> (
                "college_name" to input_school.text.toString()
            ),
            "about_me" to input_about.text.toString(),
            "height" to ""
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
        if(selectedImageIndex == 0){
            imgLoaderMain.visibility = View.VISIBLE
        }else{
            val holder = image_recycler_view.findViewHolderForAdapterPosition(selectedImageIndex-1) as RecyclerViewAdapter.MyViewHolder
            holder.imgLoader.visibility = View.VISIBLE
        }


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
                    { error -> showUploadError(error.message) }
                )
    }

    private fun showUploadResult(json: JsonObject) {
        if(selectedImageIndex == 0){
            imgLoaderMain.visibility = View.GONE
            if (json["success"].asBoolean == true) {
                if(images.isEmpty()){
                    images.add(imageUploadKey)
                }else{
                    images[0] = imageUploadKey
                }
                Picasso.get().invalidate(Utils.getImageUrl(imageUploadKey))
                Utils.showProfilePic(imageView, imageUploadKey, user!!.userDetails.gender)
                Toast.makeText(this, "File Uploaded", Toast.LENGTH_LONG).show()

            }else{

                Toast.makeText(this, json["error"].toString(), Toast.LENGTH_LONG).show()
            }
        }else{
            val holder = image_recycler_view.findViewHolderForAdapterPosition(selectedImageIndex-1) as RecyclerViewAdapter.MyViewHolder
            holder.imgLoader.visibility = View.GONE
            if (json["success"].asBoolean == true) {

                images.add(imageUploadKey)
                mAdapter.data = images
                mAdapter.notifyDataSetChanged()
                Toast.makeText(this, "File Uploaded", Toast.LENGTH_LONG).show()

            }else{
                imageView.setImageBitmap(null)
                holder.imageHolder.visibility = View.GONE
                holder.plusBtn.visibility = View.VISIBLE
                Toast.makeText(this, json["error"].toString(), Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun showUploadError(error:String?){
        Log.e("error", error)
        if(selectedImageIndex != 0){
            val holder = image_recycler_view.findViewHolderForAdapterPosition(selectedImageIndex-1) as RecyclerViewAdapter.MyViewHolder
            holder.imgLoader.visibility = View.GONE
            imageView.setImageBitmap(null)
            imageView.visibility = View.GONE
        }

        Toast.makeText(this, "An error occurred while uploading your image", Toast.LENGTH_LONG).show()
    }

    private fun showResult(json: JsonObject) {
        progressBar_cyclic.visibility = View.GONE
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
        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
    }


    override fun onResume() {
        super.onResume()
        user = AppState.create().getUser()


    }
    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
