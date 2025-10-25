package com.kluczynski.maciej.intracompanycrowdsensingv3

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.OntologyData
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.SensingRequestModel
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.UserPreferencesModel
import com.kluczynski.maciej.intracompanycrowdsensingv3.domain.*
import com.kluczynski.maciej.intracompanycrowdsensingv3.domain.files.FileManager
import com.kluczynski.maciej.intracompanycrowdsensingv3.domain.files.SharedPrefsProvider
import java.time.format.DateTimeFormatter


class MainActivity : AppCompatActivity() {

    companion object {
        const val PERMISSION_READ_AND_WRITE_STORAGE = 101
        const val READ_DATABASE_REQUEST_CODE = 420
        const val READ_USER_PREFERENCES_REQUEST_CODE = 421
        const val CHANNEL_NAME = "ICC_CHANNEL"
        const val CHANNEL_DESCRIPTION = "App for ICC examination"
        const val CHANNEL_ID = "ICC"
    }

    private val notificationManager = MyNotificationManager(this)
    private val fileManager = FileManager(this)
    private val alertManager = AlertManager(this, DateManager())
    private val sensingRequestsResultFilePathProvider = SharedPrefsProvider(this)
    private lateinit var sensingRequests: MutableList<SensingRequestModel>
    private lateinit var userPreferences: UserPreferencesModel

    @SuppressLint("ServiceCast")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        notificationManager.cancellNotification()
        notificationManager.createNotificationChannel()
        activateLoadUserPreferencesBtn()
        OntologyData.initialize(this)
    }

    private fun activateLoadUserPreferencesBtn() {
        val userPrefsBtn = findViewById<Button>(R.id.activity_main_load_user_preferences_btn)
        userPrefsBtn.setOnClickListener {
            openFileSearch(READ_USER_PREFERENCES_REQUEST_CODE)
        }
    }

    /*private fun activateLoadSensingRequestsBtn() {
        val loadBtn = findViewById<Button>(R.id.activity_main_load_sensing_requests_btn)
        loadBtn.setOnClickListener {
            //request write storage permission
            //android M - Marshmello 6.0
            sensingRequestsResultFilePathProvider.generateAndSaveUserNameInSharedPrefs()

            //todo sprawdz czy nick jest w bazie
            //todo jesli nie to zapisz do bazy danych nick
            //todo jesli tak - generuj nowy nicki znowu sprawdz
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                        PackageManager.PERMISSION_GRANTED ||
                        checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) !=
                        PackageManager.PERMISSION_GRANTED)
            ) {
                requestPermissions(
                    arrayOf(
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    PERMISSION_READ_AND_WRITE_STORAGE
                )
            }
            //only when 2 permissions are provided - open file search
            else openFileSearch(READ_DATABASE_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_READ_AND_WRITE_STORAGE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(
                    this,
                    "Permission to READ AND WRITE storage Granted",
                    Toast.LENGTH_SHORT
                ).show()
                openFileSearch(READ_DATABASE_REQUEST_CODE)
            } else {
                Toast.makeText(
                    this,
                    "Permission to READ AND WRITE storage NOT Granted",
                    Toast.LENGTH_SHORT
                ).show()
                finishAndRemoveTask()
            }
        }
    }
*/
    //find file in the filesystem
    //method to open file explorer
    private fun openFileSearch(requestCode: Int) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "text/*"
        startActivityForResult(intent, requestCode)
    }

    private fun showUserPrefsBtn() {
        val userPrefsBtn = findViewById<Button>(R.id.activity_main_load_user_preferences_btn)
        userPrefsBtn.visibility = View.VISIBLE
    }


    //metoda ktora sie wykonuje po wybraniu pliku
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
                //wczytanie danych z pliku txt do zmiennej
                //val uri: Uri = data.data!!
                sensingRequests = SensingRequestsDatabaseParser().parseTextToSensingRequestModelList()
            if (data != null) {
                //wczytanie danych z pliku txt do zmiennej
                val uri: Uri = data.data!!
                val fileContent = fileManager.readFileContent(uri)
                if (fileContent != null) {
                    try{
                        userPreferences =
                            UserPreferencesParser().parseTextToUserPreferencesModel(fileContent)
                        val examinationPlan =
                            SensingRequestsAllocationAlgorithm().allocateSensingRequests(
                                userPreferences,
                                sensingRequests
                            )
                        val examinationPlanString = convertExaminationToJsonObjects(examinationPlan)
                        FileManager(this).createScheduleFile(examinationPlanString)
                        ResultSaver(this).authenticateUserAndUploadSchedule()
                        try{
                        alertManager.scheduleAlerts(examinationPlan)
                        } catch (e: Exception) {
                            if (e.message?.contains("Maximum limit of concurrent alarms 500 reached for uid") == true) {
                                Toast.makeText(this, "Maximum number of alarms is reached, please specific shorter date range.", Toast.LENGTH_LONG).show()
                            }else{
                                Log.e("Error", "Exception: ${e.message}")
                                Toast.makeText(this,"an unknown error occurred",Toast.LENGTH_LONG).show()
                            }
                        }


                    } catch (e: Exception) {
                        Log.e("Error", "Exception: ${e.message}")
                        //there was a common error, while there were to many alarms reached. It shouldn't
                        //happen so often, but if so just shorten the length of experiment in user preferences
                        //TODO: fully remove this error, by making sure there won't be more sensing requests assigned than 500.
                        if (e.message?.contains("Maximum limit of concurrent alarms 500 reached for uid") == true) {
                            Toast.makeText(this, "Maximum number of alarms is reached, please specific shorter date range.", Toast.LENGTH_LONG).show()
                        }
                        //just an error message for not having this username in the organization model
                        else if(e.message?.contains("Username not found!") == true){
                            Toast.makeText(this, "Username not recognized by the system.", Toast.LENGTH_LONG).show()
                        }
                        else {
                        Toast.makeText(this, "Wrong file format - please try again", Toast.LENGTH_LONG).show()
                    }
                    }

                } else {
                    Toast.makeText(this, "User preferences file is empty", Toast.LENGTH_LONG).show()
                    finishAndRemoveTask()
                }
            }
    }

    private fun convertExaminationToJsonObjects(plan: MutableList<ExaminationPlanModel>): List<ExaminationPlanString> {
        val tempPlan: MutableList<ExaminationPlanString> = mutableListOf()
        for (i in plan) {
            val tempSensingRequests = mutableListOf<SensingRequestModelString>()
            for (j in i.allocatedSensingRequests) {
                tempSensingRequests.add(
                    SensingRequestModelString(
                        sensing_request_id = j.sensing_request_id,
                        priority = j.priority,
                        frequency = j.frequency,
                        desired_time_of_the_day = j.desired_time_of_the_day?.value,
                        desired_day_of_the_week = j.desired_day_of_the_week?.value,
                        content = j.content,
                        questionType = j.questionType,
                        why_ask = j.why_ask,
                        hint = j.hint,
                        time = j.time.toString(),
                        buttonOptions = j.buttonOptions.toString()
                    )
                )
            }
            val date =
                i.singleDateOfExaminationPlan.format(DateTimeFormatter.ofPattern(DateManager.DATE_FORMAT_PATTERN))
            tempPlan.add(ExaminationPlanString(date, tempSensingRequests))
        }
        return tempPlan
    }

    data class ExaminationPlanString(
        val singleDateOfExaminationPlan: String,
        val allocatedSensingRequests: MutableList<SensingRequestModelString>
    )

    data class SensingRequestModelString(
        val sensing_request_id: String,
        val priority: Int,
        val frequency: String,
        var desired_time_of_the_day: String?,
        var desired_day_of_the_week: String?,
        val content: String,
        val questionType: String,
        val why_ask: String,
        val hint: String,
        var time: String,
        var buttonOptions: String? = null,
    )
}