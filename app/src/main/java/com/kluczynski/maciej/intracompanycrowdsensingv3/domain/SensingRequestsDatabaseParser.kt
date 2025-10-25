package com.kluczynski.maciej.intracompanycrowdsensingv3.domain
import org.apache.jena.vocabulary.RDF
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.DayOfTheWeek
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.OntologyData
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.OntologyData.namespace
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.SensingRequestModel
import com.kluczynski.maciej.intracompanycrowdsensingv3.data.TimeOfTheDay

class SensingRequestsDatabaseParser {
    fun parseTextToSensingRequestModelList():MutableList<SensingRequestModel>{ //loading sensing requests from the model

        val model = OntologyData.model

        val sensingRequestClass = model.getResource(namespace + "SensingRequest") //getting the resources at their namespace

        val result = mutableListOf<SensingRequestModel>() //saving the sensing requests as results

        //getting all the individuals of sensing request database
        val individuals = model.listSubjectsWithProperty(RDF.type, sensingRequestClass)

        while (individuals.hasNext()) {
            val individual = individuals.nextResource()
            //functions to get properties in specific variables
            fun getLiteral(property: String) = individual.getProperty(model.getProperty(namespace + property))?.string ?: ""
            fun getInt(property: String) = individual.getProperty(model.getProperty(namespace + property))?.int ?: 0
            fun getList(property: String): List<String> =
                getLiteral(property).split(",").map { it.trim() }

            //internalSpace is retrieved from an object property, and therefore it is retrieved using a different function
            val internalSpace = individual.getPropertyResourceValue(model.getProperty(namespace + "adressedToInternalSpace"))
            val Space = if (internalSpace != null) {
                internalSpace.nameSpace
            } else {
                null
            }
            //saving all the properties of one sensing request to a list
            result.add(
                SensingRequestModel(
                    sensing_request_id = getLiteral("sensing_request_id"),
                    priority = getInt("priority"),
                    frequency = getLiteral("frequency"),
                    desired_time_of_the_day = TimeOfTheDay.fromString(getLiteral("desired_time_of_the_day")),
                    desired_day_of_the_week = DayOfTheWeek.fromString(getLiteral("desired_day_of_the_week")),
                    content = getLiteral("content"),
                    questionType = getLiteral("questionType"),
                    why_ask = getLiteral("why_ask"),
                    hint = getLiteral("hint"),
                    buttonOptions = getList("buttonOptions"),
                    workplace = Space,
                    time = null
                )
            )
        }
        //returning list of all sensing requests
        return result
    }
}
