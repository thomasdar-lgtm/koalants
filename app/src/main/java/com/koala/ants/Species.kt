package com.koala.ants

import java.util.Calendar

class Section(val title: String, val lines: List<String>)

class SpeciesSheet(
    val key: String,
    val name: String,
    val common: String,
    val summary: String,
    val facts: List<Pair<String, String>>,
    val sections: List<Section>,
    /** Rappels conseillés (jours) : nourrissage et eau, en fondation puis en colonie. */
    val feedFondation: Int,
    val waterFondation: Int,
    val feedColonie: Int,
    val waterColonie: Int,
    /** Hivernage conseillé : (mois, jour) de début et de fin, mois de 1 à 12. */
    val hibFrom: Pair<Int, Int>,
    val hibTo: Pair<Int, Int>,
)

object Species {
    val messor = SpeciesSheet(
        key = "messor",
        name = "Messor barbarus",
        common = "Fourmi moissonneuse",
        summary = "Granivore méditerranéenne, facile à nourrir avec des graines. Ouvrières de tailles très variées, jusqu'aux « majors » à grosse tête rouge.",
        facts = listOf(
            "Reine" to "12 à 15 mm",
            "Ouvrières" to "3 à 14 mm (polymorphes)",
            "Température" to "24 à 30 °C côté chaud",
            "Hivernage" to "Conseillé, 12 à 15 °C",
            "Fondation" to "Claustrale",
            "Essaimage" to "Surtout en automne",
        ),
        sections = listOf(
            Section("Chaleur", listOf(
                "Elle aime la chaleur : chauffe une partie du nid à 24-30 °C (câble ou tapis chauffant) et laisse une zone plus fraîche, pour qu'elle choisisse.",
                "Ne chauffe jamais tout le nid : le couvain peut se dessécher.",
            )),
            Section("Humidité", listOf(
                "Il faut deux zones : une humide pour le couvain, une sèche pour le grenier à graines.",
                "Dans un tube à essai, garde la réserve d'eau propre. Si le coton noircit ou moisit, prépare un nouveau tube à côté.",
            )),
            Section("Nourriture", listOf(
                "La base, ce sont des graines : millet, alpiste, chia, lin, graminées, pissenlit, coquelicot. Elles les broient en « pain de fourmi ».",
                "Pour la croissance, donne un petit insecte (grillon, drosophile, ver de farine coupé) environ une fois par semaine.",
                "Le sucre est très peu utile pour cette espèce. L'eau, elle, doit rester toujours disponible.",
                "Retire les graines qui moisissent et les restes d'insectes au bout de 24 à 48 h.",
            )),
            Section("Fondation", listOf(
                "Mets la reine dans un tube à essai (eau + coton), dans le noir et au calme.",
                "Tu peux lui laisser quelques graines dès le début : elle en mange, et ça accélère le développement.",
                "Les premières ouvrières (nanitiques) arrivent en 5 à 8 semaines environ, à 25-28 °C.",
                "Évite d'ouvrir ou de déplacer le tube. Le stress peut lui faire manger son couvain.",
            )),
            Section("Hivernage", listOf(
                "C'est une diapause légère, environ de décembre à février, entre 12 et 15 °C.",
                "Baisse la température progressivement et coupe le chauffage. Elles mangent peu pendant cette période.",
                "Il n'est pas strictement obligatoire, mais il est conseillé pour la santé et la longévité de la reine.",
            )),
            Section("Nid", listOf(
                "Le tube suffit jusqu'à environ 30 à 50 ouvrières. Branche-le ensuite sur une aire de chasse, puis passe à un nid avec zone sèche pour le grenier.",
                "Ne force pas le déménagement : place le nouveau nid à côté du tube, dans le noir, et laisse-les venir.",
            )),
        ),
        feedFondation = 14, waterFondation = 14, feedColonie = 7, waterColonie = 5,
        hibFrom = 12 to 1, hibTo = 2 to 15,
    )

    val lasius = SpeciesSheet(
        key = "lasius",
        name = "Lasius niger",
        common = "Fourmi noire des jardins",
        summary = "L'espèce la plus robuste pour débuter. Elle mange de tout et pardonne les erreurs, mais la croissance est lente la première année.",
        facts = listOf(
            "Reine" to "8 à 9 mm",
            "Ouvrières" to "3 à 5 mm",
            "Température" to "20 à 25 °C",
            "Hivernage" to "Obligatoire, 5 à 10 °C",
            "Fondation" to "Claustrale stricte",
            "Essaimage" to "Juin à août",
        ),
        sections = listOf(
            Section("Chaleur", listOf(
                "La température ambiante de la maison suffit (20-25 °C). Un léger chauffage accélère la croissance, mais il n'est pas nécessaire.",
            )),
            Section("Humidité", listOf(
                "Une humidité moyenne suffit : il faut une réserve d'eau dans le tube ou un coin humide dans le nid.",
                "Si le coton du tube moisit ou que l'eau baisse beaucoup, prépare un nouveau tube à côté de l'ancien.",
            )),
            Section("Nourriture", listOf(
                "Côté sucre : miel dilué, eau sucrée ou petits morceaux de fruit.",
                "Côté protéines : petits insectes (drosophiles, grillons ou blattes coupés), indispensables pour faire grandir le couvain.",
                "En colonie, donne du sucre et des insectes 2 à 3 fois par semaine. Retire les restes au bout de 24 à 48 h.",
            )),
            Section("Fondation", listOf(
                "La fondation est claustrale stricte : la reine vit sur ses réserves. Ne la nourris pas avant les premières ouvrières.",
                "Laisse le tube dans le noir et au calme, sans l'ouvrir. Un coup d'œil rapide de temps en temps suffit.",
                "Les premières ouvrières (nanitiques) arrivent en 6 à 10 semaines environ, selon la température.",
                "Une reine capturée en fin d'été peut passer l'hiver sans ouvrières. C'est normal : elles arriveront au printemps.",
                "Chez cette espèce, les nymphes sont dans un cocon beige.",
            )),
            Section("Hivernage", listOf(
                "Il est obligatoire, environ de mi-novembre à fin février, entre 5 et 10 °C (garage frais, cave, ou bac à légumes du frigo).",
                "Baisse la température progressivement sur une à deux semaines. Ne donne plus de nourriture, mais garde de l'eau.",
                "Sans hivernage, la reine s'épuise et la colonie décline.",
            )),
            Section("Nid", listOf(
                "Le tube suffit jusqu'à environ 50 à 100 ouvrières. Ensuite, passe à un nid (plâtre, ytong ou acrylique) relié à une aire de chasse.",
                "Une colonie adulte peut dépasser 10 000 ouvrières, et la reine peut vivre plus de 15 ans.",
            )),
        ),
        feedFondation = 0, waterFondation = 14, feedColonie = 3, waterColonie = 7,
        hibFrom = 11 to 15, hibTo = 3 to 1,
    )

    val all = listOf(messor, lasius)
    fun of(key: String) = all.find { it.key == key }

    fun defaultFeed(key: String, stage: Stage) = of(key)?.let { if (stage == Stage.Fondation) it.feedFondation else it.feedColonie }
        ?: if (stage == Stage.Fondation) 0 else 4
    fun defaultWater(key: String, stage: Stage) = of(key)?.let { if (stage == Stage.Fondation) it.waterFondation else it.waterColonie } ?: 7

    /** Prochaines dates d'hivernage conseillées (début dans le futur, ou en cours). */
    fun nextHibernation(key: String, now: Long = System.currentTimeMillis()): Pair<Long, Long>? {
        val s = of(key) ?: return null
        fun at(year: Int, md: Pair<Int, Int>) = Calendar.getInstance().apply {
            clear(); set(year, md.first - 1, md.second, 12, 0)
        }.timeInMillis
        val y = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.YEAR)
        // L'hivernage chevauche le changement d'année : on cherche celui qui n'est pas encore fini
        for (yy in listOf(y - 1, y)) {
            val start = at(yy, s.hibFrom)
            val end = at(if (s.hibTo.first < s.hibFrom.first) yy + 1 else yy, s.hibTo)
            if (dayStart(end) >= dayStart(now)) return start to end
        }
        return null
    }

    /** Étapes communes de la fondation d'une colonie. */
    val stages = listOf(
        "Reine seule" to "Elle s'installe et pond un petit tas d'œufs dans les premiers jours.",
        "Œufs" to "Ils éclosent en larves en 1 à 3 semaines environ, selon la chaleur.",
        "Larves" to "Elles grossissent pendant 2 à 4 semaines, nourries par la reine.",
        "Nymphes" to "Elles deviennent des ouvrières en 2 à 3 semaines environ. Chez Lasius elles sont dans un cocon, chez Messor elles sont nues.",
        "Nanitiques" to "Ce sont les premières ouvrières, plus petites que les suivantes. C'est à partir de là qu'on commence à nourrir.",
        "Colonie" to "La croissance s'accélère. On passe au nid quand le tube devient trop petit ou que son eau s'épuise.",
    )
}
