package com.kluczynski.maciej.intracompanycrowdsensingv3.data

import android.content.Context
import org.apache.jena.ontology.OntModel
import org.apache.jena.ontology.OntModelSpec
import org.apache.jena.rdf.model.ModelFactory

object OntologyData {
    lateinit var model: OntModel  //Ontology model containing both the ontology schema and its instances
    val namespace = "http://www.example.org/organization#" //Namespace off an organization
    fun initialize(context: Context) {
        try {
            val inputStream = context.assets.open("model.ttl")  //Loading the file with ontology and its instances
            model = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM)
            model.read(inputStream, null, "TURTLE")
        } catch (e: Exception) {
            e.printStackTrace()
            println("An error occured during reading OWL model: ${e.message}")
        }
    }
}