package formation

import formation.configuration.creerCatalogue
import formation.page.Page

fun main() {
    print(Page().afficher(creerCatalogue()))
}
