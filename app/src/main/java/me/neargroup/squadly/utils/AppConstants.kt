package me.neargroup.squadly.utils

object AppConstants {

    // shared preferences name
    const val SHARED_PREF_NAME = "com.squadly"
    var CURRENT_TIME = ""  // version code for glide changes after net connection availability

    // constant keys for shared preferences
    const val OLD_FIREBASE_TOKEN = "old_firebase_token"
    const val FIREBASE_TOKEN = "firebase_token"
    const val MESSAGES = "messages"
    const val MATCHES = "matches"
    const val USER = "user"
    const val IS_MATCH_ID = "is_match_id"

    // constant variable for application
    const val CHANNEL_ID = "123456789"
    const val SELF = "self"
    const val PARTNER = "partner"
    const val PAGE = "page"
    const val NO_MATCH_ID = "no_match_id"
    const val BASE_URL_NOT_FOR_TOAST = "app.squadly.me"
    //const val BASE_URL = "http://squadly-test.us-west-2.elasticbeanstalk.com/"
    const val BASE_URL = "http://app.squadly.me/"

    // request codes
    const val CAMERA_PERMISSIONS_RESULT = 101
    const val GALLERY_PERMISSIONS_RESULT  = 102
    const val GALLERY_REQUEST_CODE  = 100
    const val CAMERA_REQUEST_CODE  = 200
    const val EDIT_PROFILE_REQUEST = 300
    const val LOCATION_REQUEST_CODE = 1000

    //fireStore keys to be fetched
    const val USER_DATA = "userdata"
    const val PAUSED = "paused"
    const val PAUSE_TILL = "pause_till"
    const val SQUAD_ID = "squad_id"
    const val CHATS ="chats"
    const val DATE = "date"
    const val CHAT_DATA = "chatdata"
    const val SQUADS = "squads"

    //const val matchSquadId = ""
    const val MATCH_ID = "match_id"


    // squadly room db
    const val SQUADLY_DB_NAME = "squadly_db"
    const val DB_VERSION = 1

}