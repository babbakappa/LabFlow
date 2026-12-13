package home.babbakappa.labflow.database.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import home.babbakappa.labflow.manager.NOT_ACTIVE
import home.babbakappa.labflow.manager.NOT_DONE

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,

    @ColumnInfo(name = "subject_name")
    var subjectName: String,

    @ColumnInfo(name = "lab_number")
    var labNumber: String,

    @ColumnInfo(name = "lab_topic")
    var labTopic: String,

    @ColumnInfo(name = "status_1")
    var status1: Int = NOT_DONE,

    @ColumnInfo(name = "status_2")
    var status2: Int = NOT_ACTIVE,

    @ColumnInfo(name = "status_3")
    var status3: Int = NOT_ACTIVE,

    @ColumnInfo(name = "status_4")
    var status4: Int = NOT_ACTIVE,

    @ColumnInfo(name = "grade")
    var grade: Int,

    @ColumnInfo(name = "done")
    var done: Boolean

)