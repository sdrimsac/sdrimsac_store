package com.example.sdrimsac_app.models

data class PrintJob(
    val area_id: Int,
    val copies: Int,
    val direct_printing: Boolean,
    val document_type: String,
    val is_from_box: Boolean,
    val multiple_boxes: Boolean,
    val orden_id: Int,
    val print: String,
    val printer: String,
    val printing: Boolean,
    val type_user: String,
    val user_establishment_id: Int,
    val user_establishment_id_printer: Int,
    val user_id: Int,
    val zone_id: Int,
    var state: Int = STATE_CREATED
) {
    companion object {
        const val STATE_CREATED = 1
        const val STATE_QUEUED = 2
        const val STATE_STARTED = 3
        const val STATE_COMPLETED = 4
        const val STATE_FAILED = 5
    }
    val isCompleted: Boolean
        get() = state == STATE_COMPLETED

    val isFailed: Boolean
        get() = state == STATE_FAILED

}