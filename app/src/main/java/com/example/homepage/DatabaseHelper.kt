package com.example.homepage

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "RegistrationDB.db"
        private const val DATABASE_VERSION = 3 // Updated from 2 to 3

        // User table constants
        private const val TABLE_NAME = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_FIRST_NAME = "first_name"
        private const val COLUMN_LAST_NAME = "last_name"
        private const val COLUMN_USER_ID = "user_id"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PHONE = "phone"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_SECURITY_QUESTION = "security_question"
        private const val COLUMN_SECURITY_ANSWER = "security_answer"
        private const val COLUMN_ZIP_CODE = "zip_code" // New column
        private const val COLUMN_DL_EXPIRATION_DATE = "dl_expiration_date" // New column

        // Vehicle table constants
        private const val VEHICLE_TABLE_NAME = "vehicles"
        private const val COLUMN_VEHICLE_ID = "id"
        private const val COLUMN_VEHICLE_MAKE = "make"
        private const val COLUMN_VEHICLE_MODEL = "model"
        private const val COLUMN_VEHICLE_YEAR = "year"
        private const val COLUMN_VEHICLE_COLOR = "color"
        private const val COLUMN_VEHICLE_VIN = "vin"
        private const val COLUMN_VEHICLE_LICENSE = "license"
        private const val COLUMN_VEHICLE_MILEAGE = "mileage"
        private const val COLUMN_VEHICLE_LAST_OIL_CHANGE = "lastOilChange"
        private const val COLUMN_VEHICLE_LAST_ATF_CHANGE = "lastATFChange"
        private const val COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE = "lastAirFilterChange"
        private const val COLUMN_VEHICLE_LAST_BRAKE_INSPECTION = "lastBrakeInspection"
        private const val COLUMN_VEHICLE_LAST_TIRE_ROTATION = "lastTireRotation"
        private const val COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION = "lastAnnualInspection"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Create users table
        val createUserTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FIRST_NAME TEXT NOT NULL,
                $COLUMN_LAST_NAME TEXT NOT NULL,
                $COLUMN_USER_ID TEXT UNIQUE NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PHONE TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_SECURITY_QUESTION TEXT NOT NULL,
                $COLUMN_SECURITY_ANSWER TEXT NOT NULL,
                $COLUMN_ZIP_CODE TEXT,
                $COLUMN_DL_EXPIRATION_DATE TEXT
            )
        """
        db?.execSQL(createUserTableQuery)

        // Create vehicles table
        val createVehicleTableQuery = """
            CREATE TABLE $VEHICLE_TABLE_NAME (
                $COLUMN_VEHICLE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_VEHICLE_MAKE TEXT NOT NULL,
                $COLUMN_VEHICLE_MODEL TEXT NOT NULL,
                $COLUMN_VEHICLE_YEAR INTEGER NOT NULL,
                $COLUMN_VEHICLE_COLOR TEXT NOT NULL,
                $COLUMN_VEHICLE_VIN TEXT UNIQUE NOT NULL,
                $COLUMN_VEHICLE_LICENSE TEXT UNIQUE,
                $COLUMN_VEHICLE_MILEAGE INTEGER,
                $COLUMN_VEHICLE_LAST_OIL_CHANGE TEXT,
                $COLUMN_VEHICLE_LAST_ATF_CHANGE TEXT,
                $COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE TEXT,
                $COLUMN_VEHICLE_LAST_BRAKE_INSPECTION TEXT,
                $COLUMN_VEHICLE_LAST_TIRE_ROTATION TEXT,
                $COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION TEXT
                
            )
        """
        db?.execSQL(createVehicleTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Version 2: Create vehicles table
            val createVehicleTableQuery = """
                CREATE TABLE $VEHICLE_TABLE_NAME (
                    $COLUMN_VEHICLE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_VEHICLE_MAKE TEXT NOT NULL,
                    $COLUMN_VEHICLE_MODEL TEXT NOT NULL,
                    $COLUMN_VEHICLE_YEAR INTEGER NOT NULL,
                    $COLUMN_VEHICLE_COLOR TEXT NOT NULL,
                    $COLUMN_VEHICLE_VIN TEXT UNIQUE NOT NULL,
                    $COLUMN_VEHICLE_LICENSE TEXT UNIQUE,
                    $COLUMN_VEHICLE_MILEAGE INTEGER,
                    $COLUMN_VEHICLE_LAST_OIL_CHANGE TEXT,
                    $COLUMN_VEHICLE_LAST_ATF_CHANGE TEXT,
                    $COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE TEXT,
                    $COLUMN_VEHICLE_LAST_BRAKE_INSPECTION TEXT,
                    $COLUMN_VEHICLE_LAST_TIRE_ROTATION TEXT,
                    $COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION TEXT
                )
            """
            db?.execSQL(createVehicleTableQuery)
        }
        if (oldVersion < 3) {
            // Version 3: Add new columns to users table
            db?.execSQL("ALTER TABLE $TABLE_NAME ADD COLUMN $COLUMN_ZIP_CODE TEXT")
            db?.execSQL("ALTER TABLE $TABLE_NAME ADD COLUMN $COLUMN_DL_EXPIRATION_DATE TEXT")
        }
        // Handle future upgrades
    }

    // Insert a new user into the database
    fun insertUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FIRST_NAME, user.firstName)
            put(COLUMN_LAST_NAME, user.lastName)
            put(COLUMN_USER_ID, user.userId)
            put(COLUMN_EMAIL, user.email)
            put(COLUMN_PHONE, user.phone)
            put(COLUMN_PASSWORD, user.password)
            put(COLUMN_SECURITY_QUESTION, user.securityQuestion)
            put(COLUMN_SECURITY_ANSWER, user.securityAnswer)
            put(COLUMN_ZIP_CODE, user.zipCode)
            put(COLUMN_DL_EXPIRATION_DATE, user.dlExpirationDate)
        }
        val result = db.insert(TABLE_NAME, null, values)
        db.close()
        return result
    }

    // Retrieve a user by user ID
    fun getUserByUserId(userId: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                firstName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                lastName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                securityQuestion = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_QUESTION
                    )
                ),
                securityAnswer = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_ANSWER
                    )
                ),
                zipCode = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ZIP_CODE)) ?: "",
                dlExpirationDate = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_DL_EXPIRATION_DATE
                    )
                ) ?: ""
            )
        }
        cursor.close()
        db.close()
        return user
    }

    // Retrieve the user's profile information
    fun getUserProfile(userId: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                firstName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                lastName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                securityQuestion = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_QUESTION
                    )
                ),
                securityAnswer = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_ANSWER
                    )
                ),
                zipCode = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ZIP_CODE)) ?: "",
                dlExpirationDate = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_DL_EXPIRATION_DATE
                    )
                ) ?: ""
            )
        }
        cursor.close()
        db.close()
        return user
    }

    // Update the user's profile information
    fun updateUserProfile(user: User): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FIRST_NAME, user.firstName)
            put(COLUMN_LAST_NAME, user.lastName)
            put(COLUMN_EMAIL, user.email)
            put(COLUMN_PHONE, user.phone)
            put(COLUMN_PASSWORD, user.password)
            put(COLUMN_ZIP_CODE, user.zipCode)
            put(COLUMN_DL_EXPIRATION_DATE, user.dlExpirationDate)
            // Note: Update security question and answer if necessary
        }
        val result = db.update(TABLE_NAME, values, "$COLUMN_USER_ID = ?", arrayOf(user.userId))
        db.close()
        return result
    }

    // Insert a new vehicle into the database
    fun insertVehicle(vehicle: Vehicle): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_VEHICLE_MAKE, vehicle.make)
            put(COLUMN_VEHICLE_MODEL, vehicle.model)
            put(COLUMN_VEHICLE_YEAR, vehicle.year)
            put(COLUMN_VEHICLE_COLOR, vehicle.color)
            put(COLUMN_VEHICLE_VIN, vehicle.vin)
            put(COLUMN_VEHICLE_LICENSE, vehicle.license)
            put(COLUMN_VEHICLE_MILEAGE, vehicle.mileage)
            put(COLUMN_VEHICLE_LAST_OIL_CHANGE, vehicle.lastOilChange)
            put(COLUMN_VEHICLE_LAST_ATF_CHANGE, vehicle.lastATFChange)
            put(COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE, vehicle.lastAirFilterChange)
            put(COLUMN_VEHICLE_LAST_BRAKE_INSPECTION, vehicle.lastBrakeInspection)
            put(COLUMN_VEHICLE_LAST_TIRE_ROTATION, vehicle.lastTireRotation)
            put(COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION, vehicle.lastAnnualInspection)
        }
        return try {
            val result = db.insertOrThrow(VEHICLE_TABLE_NAME, null, values)
            result
        } catch (e: SQLiteConstraintException) {
            -1L
        } finally {
            db.close()
        }
    }

    // Retrieve all vehicles from the database
    fun getAllVehicles(): List<Vehicle> {
        val db = readableDatabase
        val vehicleList = mutableListOf<Vehicle>()

        val cursor = db.query(
            VEHICLE_TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val vehicle = Vehicle(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_ID)),
                    make = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_MAKE)),
                    model = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_MODEL)),
                    year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_YEAR)),
                    color = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_COLOR)),
                    vin = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_VIN)),
                    license = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_LICENSE)),
                    mileage = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_MILEAGE)),
                    lastOilChange = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            COLUMN_VEHICLE_LAST_OIL_CHANGE
                        )
                    ),
                    lastATFChange = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            COLUMN_VEHICLE_LAST_ATF_CHANGE
                        )
                    ),
                    lastAirFilterChange = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE
                        )
                    ),
                    lastBrakeInspection = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            COLUMN_VEHICLE_LAST_BRAKE_INSPECTION
                        )
                    ),
                    lastTireRotation = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            COLUMN_VEHICLE_LAST_TIRE_ROTATION
                        )
                    ),
                    lastAnnualInspection = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION
                        )
                    )
                )
                vehicleList.add(vehicle)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return vehicleList
    }

    fun updateUserPassword(userId: String, newPassword: String): Boolean {
        val user = getUserByUserId(userId)
        return if (user != null) {
            val updatedUser = user.copy(password = newPassword)
            updateUserProfile(updatedUser) > 0
        } else {
            false
        }
    }

    // Retrieve a user by email
    fun getUserByEmail(email: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            null,
            "$COLUMN_EMAIL = ?",
            arrayOf(email),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                firstName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                lastName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                securityQuestion = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_QUESTION
                    )
                ),
                securityAnswer = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_ANSWER
                    )
                ),
                zipCode = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ZIP_CODE)) ?: "",
                dlExpirationDate = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_DL_EXPIRATION_DATE
                    )
                ) ?: ""
            )
        }
        cursor.close()
        db.close()
        return user
    }

    // Retrieve a user by phone number
    fun getUserByPhone(phone: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            null,
            "$COLUMN_PHONE = ?",
            arrayOf(phone),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                firstName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                lastName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                securityQuestion = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_QUESTION
                    )
                ),
                securityAnswer = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_SECURITY_ANSWER
                    )
                ),
                zipCode = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ZIP_CODE)) ?: "",
                dlExpirationDate = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_DL_EXPIRATION_DATE
                    )
                ) ?: ""
            )
        }
        cursor.close()
        db.close()
        return user
    }

    fun deleteVehicle(vehicle: Vehicle) {
        val db = this.writableDatabase
        val selection = "id = ?"
        val selectionArgs = arrayOf(vehicle.id.toString())

        db.delete("vehicles", selection, selectionArgs)
        db.close()
    }

    fun getVehicleById(vehicleId: String): Vehicle? {
        val db = this.readableDatabase

        // Query to fetch the vehicle based on the ID
        val query = "SELECT * FROM $VEHICLE_TABLE_NAME WHERE $COLUMN_VEHICLE_ID = ?"
        val cursor: Cursor = db.rawQuery(query, arrayOf(vehicleId))

        var vehicle: Vehicle? = null // Initialize as null

        if (cursor.moveToFirst()) {
            // Only one vehicle will be returned, so no need for a loop
            vehicle = Vehicle(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_ID)),
                make = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_MAKE)),
                model = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_MODEL)),
                year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_YEAR)),
                color = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_COLOR)),
                vin = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_VIN)),
                license = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_LICENSE)),
                mileage = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_MILEAGE)),
                lastOilChange = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_VEHICLE_LAST_OIL_CHANGE
                    )
                ),
                lastATFChange = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_VEHICLE_LAST_ATF_CHANGE
                    )
                ),
                lastAirFilterChange = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE
                    )
                ),
                lastBrakeInspection = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_VEHICLE_LAST_BRAKE_INSPECTION
                    )
                ),
                lastTireRotation = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_VEHICLE_LAST_TIRE_ROTATION
                    )
                ),
                lastAnnualInspection = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION
                    )
                )
            )
        }

        cursor.close()
        db.close()

        return vehicle
    }

    fun updateVehicle(vehicle: Vehicle): Long {
        val db = this.writableDatabase

        // Values to update
        val values = ContentValues().apply {
            put(COLUMN_VEHICLE_MAKE, vehicle.make)
            put(COLUMN_VEHICLE_MODEL, vehicle.model)
            put(COLUMN_VEHICLE_YEAR, vehicle.year)
            put(COLUMN_VEHICLE_COLOR, vehicle.color)
            put(COLUMN_VEHICLE_VIN, vehicle.vin)
            put(COLUMN_VEHICLE_LICENSE, vehicle.license)
            put(COLUMN_VEHICLE_MILEAGE, vehicle.mileage)
            put(COLUMN_VEHICLE_LAST_OIL_CHANGE, vehicle.lastOilChange)
            put(COLUMN_VEHICLE_LAST_ATF_CHANGE, vehicle.lastATFChange)
            put(COLUMN_VEHICLE_LAST_AIR_FILTER_CHANGE, vehicle.lastAirFilterChange)
            put(COLUMN_VEHICLE_LAST_BRAKE_INSPECTION, vehicle.lastBrakeInspection)
            put(COLUMN_VEHICLE_LAST_TIRE_ROTATION, vehicle.lastTireRotation)
            put(COLUMN_VEHICLE_LAST_ANNUAL_INSPECTION, vehicle.lastAnnualInspection)
        }

        // Update query
        val selection = "$COLUMN_VEHICLE_ID = ?"
        val selectionArgs = arrayOf(vehicle.id.toString())

        // Execute the update query
        val rowsAffected = db.update(
            VEHICLE_TABLE_NAME,
            values,
            selection,
            selectionArgs
        )

        db.close()
        return rowsAffected.toLong()  // Return the number of rows affected
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateNextMaintenance(lastDate: String, intervalMonths: Int): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return try {
            val lastMaintenanceDate = LocalDate.parse(lastDate, formatter)
            lastMaintenanceDate.plusMonths(intervalMonths.toLong()).format(formatter)
        } catch (e: Exception) {
            "Not Available"
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getUpcomingMaintenance(vehicleId: Long): List<Pair<String, String>> {
        val db = readableDatabase
        val query = "SELECT lastOilChange, lastATFChange, lastAirFilterChange, " +
                "lastBrakeInspection, lastTireRotation, lastAnnualInspection FROM $VEHICLE_TABLE_NAME WHERE id = ?"
        val cursor = db.rawQuery(query, arrayOf(vehicleId.toString()))

        val upcomingMaintenance = mutableListOf<Pair<String, String>>()
        if (cursor.moveToFirst()) {
            fun formatDateOrUnavailable(date: String?, intervalMonths: Int): String {
                return if (date.isNullOrBlank()) "Not Available" else calculateNextMaintenance(
                    date,
                    intervalMonths
                )
            }

            upcomingMaintenance.add("Oil Change" to formatDateOrUnavailable(cursor.getString(0), 6))
            upcomingMaintenance.add(
                "ATF Change" to formatDateOrUnavailable(
                    cursor.getString(1),
                    24
                )
            )
            upcomingMaintenance.add(
                "Air Filter Change" to formatDateOrUnavailable(
                    cursor.getString(
                        2
                    ), 12
                )
            )
            upcomingMaintenance.add(
                "Brake Inspection" to formatDateOrUnavailable(
                    cursor.getString(3),
                    12
                )
            )
            upcomingMaintenance.add(
                "Tire Rotation" to formatDateOrUnavailable(
                    cursor.getString(4),
                    6
                )
            )
            upcomingMaintenance.add(
                "Annual Inspection" to formatDateOrUnavailable(
                    cursor.getString(
                        5
                    ), 12
                )
            )
        }
        cursor.close()
        db.close()
        return upcomingMaintenance.filter { it.second != "Not Available" }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun markMaintenanceAsCompleted(vehicleId: Long, taskName: String, intervalMonths: Int) {
        val db = writableDatabase

        // Query the current last maintenance date for the specific task
        val query = "SELECT $taskName FROM vehicles WHERE id = ?"
        val cursor = db.rawQuery(query, arrayOf(vehicleId.toString()))
        if (!cursor.moveToFirst()) {
            cursor.close()
            db.close()
            throw IllegalStateException("Vehicle with ID $vehicleId not found")
        }

        val lastMaintenanceDate = cursor.getString(0) ?: LocalDate.now().toString()
        cursor.close()

        // Calculate the next due date based on the last maintenance date
        val nextDueDate = try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val lastDate = LocalDate.parse(lastMaintenanceDate, formatter)
            lastDate.plusMonths(intervalMonths.toLong()).toString()
        } catch (e: Exception) {
            LocalDate.now().plusMonths(intervalMonths.toLong()).toString()
        }

        // Update the relevant maintenance field with the next due date
        val contentValues = ContentValues().apply {
            when (taskName) {
                "lastOilChange" -> put("lastOilChange", nextDueDate)
                "lastATFChange" -> put("lastATFChange", nextDueDate)
                "lastAirFilterChange" -> put("lastAirFilterChange", nextDueDate)
                "lastBrakeInspection" -> put("lastBrakeInspection", nextDueDate)
                "lastTireRotation" -> put("lastTireRotation", nextDueDate)
                "lastAnnualInspection" -> put("lastAnnualInspection", nextDueDate)
                else -> throw IllegalArgumentException("Unknown task name: $taskName")
            }
        }

        // Perform the database update
        val rowsAffected = db.update(
            "vehicles",
            contentValues,
            "id = ?",
            arrayOf(vehicleId.toString())
        )
        db.close()

        // Check if the update was successful
        if (rowsAffected == 0) {
            throw IllegalStateException("Failed to update the database for task: $taskName")
        }
    }

}






