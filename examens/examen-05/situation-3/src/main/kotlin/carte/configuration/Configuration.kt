package carte.configuration

import carte.recherche.Geocodeur
import carte.recherche.GeocodeurHistorique
import worldmap.WorldMapClient

fun creerGeocodeur(client: WorldMapClient, appelsParJour: Int): Geocodeur = GeocodeurHistorique(client)
