package com.kluczynski.maciej.intracompanycrowdsensingv3.domain

import com.kluczynski.maciej.intracompanycrowdsensingv3.data.SensingRequestModel
import java.time.LocalDate

data class ExaminationPlanModel(
    val singleDateOfExaminationPlan: LocalDate,
    var allocatedSensingRequests: MutableList<SensingRequestModel>
)
