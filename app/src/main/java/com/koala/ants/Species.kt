package com.koala.ants

import java.util.Calendar

class Section(val title: String, val lines: List<String>)

class SpeciesSheet(
    val key: String,
    val name: String,
    val common: String,
    val summary: String,
    /** Niveau d'élevage : Débutant, Facile, Intermédiaire. */
    val level: String = "Débutant",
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


    private fun sheet(
        key: String, name: String, common: String, level: String, summary: String,
        facts: List<Pair<String, String>>, sections: List<Section>,
        feed: Pair<Int, Int>, water: Pair<Int, Int>, hibFrom: Pair<Int, Int>, hibTo: Pair<Int, Int>,
    ) = SpeciesSheet(key, name, common, summary, level, facts, sections, feed.first, water.first, feed.second, water.second, hibFrom, hibTo)

    val camponotus = sheet(
        "camponotus", "Camponotus cruentatus", "Fourmi charpentière", "Facile",
        "Grande fourmi méditerranéenne, spectaculaire avec ses majors à grosse tête. Très robuste, mais sa croissance est lente.",
        listOf(
            "Reine" to "16 à 18 mm", "Ouvrières" to "6 à 14 mm (polymorphes)",
            "Température" to "25 à 28 °C côté chaud", "Hivernage" to "Conseillé, 12 à 15 °C",
            "Fondation" to "Claustrale", "Essaimage" to "Printemps",
        ),
        listOf(
            Section("Chaleur", listOf("Elle aime la chaleur : chauffe une partie du nid à 25-28 °C et laisse une zone plus fraîche.")),
            Section("Humidité", listOf("L'humidité doit rester modérée. Une réserve d'eau dans le tube ou un coin humide dans le nid suffit.")),
            Section("Nourriture", listOf(
                "Côté sucre : miel dilué, eau sucrée, fruits. Elle en consomme beaucoup.",
                "Côté protéines : grillons, blattes ou vers de farine coupés, 1 à 2 fois par semaine en colonie.",
                "Retire les restes au bout de 24 à 48 h.",
            )),
            Section("Fondation", listOf(
                "La fondation est claustrale : ne la nourris pas avant les premières ouvrières.",
                "Les premières ouvrières arrivent en 2 à 3 mois environ. Les nymphes sont dans un cocon.",
                "La première année, la colonie reste petite. C'est normal pour ce genre.",
            )),
            Section("Hivernage", listOf("Il est conseillé, environ de décembre à février, entre 12 et 15 °C, sans chauffage.")),
            Section("Nid", listOf(
                "Le tube suffit longtemps, jusqu'à 20 à 40 ouvrières. Prévois ensuite un nid avec des chambres larges pour les majors.",
                "Elle peut ronger le bois tendre : préfère l'acrylique, le plâtre ou le ytong.",
            )),
        ),
        feed = 0 to 4, water = 14 to 7, hibFrom = 12 to 1, hibTo = 2 to 15,
    )

    val pheidole = sheet(
        "pheidole", "Pheidole pallidula", "Fourmi à grosse tête", "Facile",
        "Petite fourmi très active, avec deux castes : des ouvrières minuscules et des soldats à grosse tête. La colonie grandit vite.",
        listOf(
            "Reine" to "6 à 7 mm", "Ouvrières" to "2 à 3 mm, soldats 4 mm",
            "Température" to "24 à 28 °C", "Hivernage" to "Conseillé, 12 à 15 °C",
            "Fondation" to "Claustrale", "Essaimage" to "Juin à août",
        ),
        listOf(
            Section("Chaleur", listOf("Elle aime la chaleur : 24-28 °C sur une partie du nid accélère beaucoup la croissance.")),
            Section("Humidité", listOf("Il faut une humidité moyenne, avec une zone humide pour le couvain.")),
            Section("Nourriture", listOf(
                "Elle mange de tout : petits insectes, miel dilué et quelques graines.",
                "Les protéines sont importantes : donne des insectes 2 à 3 fois par semaine en colonie.",
            )),
            Section("Fondation", listOf(
                "La fondation est claustrale : ne la nourris pas avant les premières ouvrières.",
                "Les premières ouvrières arrivent en 5 à 8 semaines environ, à 25 °C. Les nymphes sont nues.",
            )),
            Section("Hivernage", listOf("Il est conseillé, environ de décembre à février, entre 12 et 15 °C.")),
            Section("Nid", listOf(
                "Les ouvrières sont minuscules et s'échappent facilement : vérifie que tout est bien étanche, avec un antifuite sur les bords de l'aire de chasse.",
                "La colonie peut atteindre plusieurs milliers d'ouvrières.",
            )),
        ),
        feed = 0 to 3, water = 14 to 5, hibFrom = 12 to 1, hibTo = 2 to 15,
    )

    val tetramorium = sheet(
        "tetramorium", "Tetramorium immigrans", "Fourmi des pavés", "Débutant",
        "Petite fourmi très commune et très résistante, souvent trouvée sous les dalles. Les colonies deviennent vite nombreuses.",
        listOf(
            "Reine" to "7 à 8 mm", "Ouvrières" to "2,5 à 4 mm",
            "Température" to "22 à 26 °C", "Hivernage" to "Obligatoire, 5 à 10 °C",
            "Fondation" to "Claustrale", "Essaimage" to "Juin à juillet",
        ),
        listOf(
            Section("Chaleur", listOf("La température de la maison convient. Un léger chauffage (24-26 °C) accélère la croissance.")),
            Section("Humidité", listOf("Il faut une humidité moyenne, avec une réserve d'eau toujours disponible.")),
            Section("Nourriture", listOf(
                "Elle est omnivore : petits insectes, miel dilué et graines (elle aime les graines).",
                "En colonie, nourris 2 à 3 fois par semaine.",
            )),
            Section("Fondation", listOf(
                "La fondation est claustrale : ne la nourris pas avant les premières ouvrières.",
                "Les premières ouvrières arrivent en 6 à 8 semaines environ. Les nymphes sont nues.",
            )),
            Section("Hivernage", listOf("Il est obligatoire, environ de mi-novembre à fin février, entre 5 et 10 °C.")),
            Section("Nid", listOf(
                "Elle est petite et sait s'échapper : soigne l'étanchéité et mets un antifuite.",
                "Elle est agressive envers les autres colonies : ne mélange jamais deux colonies.",
            )),
        ),
        feed = 0 to 3, water = 14 to 7, hibFrom = 11 to 15, hibTo = 3 to 1,
    )

    val myrmica = sheet(
        "myrmica", "Myrmica rubra", "Fourmi rouge", "Intermédiaire",
        "Fourmi rousse des jardins humides, qui pique. Elle aime la fraîcheur et l'humidité, et vit souvent avec plusieurs reines.",
        listOf(
            "Reine" to "5,5 à 6,5 mm", "Ouvrières" to "4 à 5 mm",
            "Température" to "20 à 24 °C", "Hivernage" to "Obligatoire, 5 à 8 °C",
            "Fondation" to "Semi-claustrale", "Essaimage" to "Août à septembre",
        ),
        listOf(
            Section("Chaleur", listOf("Pas de chauffage : elle préfère la fraîcheur. Au-delà de 26 °C, elle souffre.")),
            Section("Humidité", listOf("Il faut une humidité élevée : le nid ne doit jamais sécher.")),
            Section("Nourriture", listOf(
                "Elle est surtout carnivore : petits insectes tués (drosophiles, grillons coupés).",
                "Elle prend aussi du miel dilué. Nourris 2 à 3 fois par semaine.",
            )),
            Section("Fondation", listOf(
                "La fondation est semi-claustrale : la reine doit être nourrie pendant la fondation, avec de petits insectes et du miel dilué.",
                "Elle accepte d'autres reines : les colonies sont souvent polygynes.",
                "Les premières ouvrières arrivent en 6 à 10 semaines environ. Les nymphes sont nues.",
            )),
            Section("Hivernage", listOf("Il est obligatoire, environ de novembre à fin février, entre 5 et 8 °C.")),
            Section("Nid", listOf(
                "Elle pique : manipule avec précaution.",
                "Un nid en plâtre ou en ytong bien humidifié lui convient bien.",
            )),
        ),
        feed = 7 to 3, water = 7 to 4, hibFrom = 11 to 1, hibTo = 2 to 28,
    )

    val formica = sheet(
        "formica", "Formica fusca", "Fourmi noir-cendré", "Débutant",
        "Fourmi grise et rapide, très craintive. Elle est facile à élever et ses ouvrières sont agréables à observer.",
        listOf(
            "Reine" to "10 à 11 mm", "Ouvrières" to "4,5 à 7 mm",
            "Température" to "20 à 26 °C", "Hivernage" to "Obligatoire, 5 à 10 °C",
            "Fondation" to "Claustrale", "Essaimage" to "Juin à juillet",
        ),
        listOf(
            Section("Chaleur", listOf("La température de la maison suffit. Un léger chauffage accélère la croissance.")),
            Section("Humidité", listOf("Il faut une humidité moyenne, avec une réserve d'eau dans le tube ou un coin humide.")),
            Section("Nourriture", listOf(
                "Côté sucre : miel dilué ou eau sucrée. Côté protéines : petits insectes.",
                "En colonie, nourris 2 à 3 fois par semaine.",
            )),
            Section("Fondation", listOf(
                "La fondation est claustrale : ne la nourris pas avant les premières ouvrières.",
                "Les premières ouvrières arrivent en 6 à 8 semaines environ. Les nymphes sont dans un cocon.",
                "Elle est très craintive : évite les vibrations et la lumière.",
            )),
            Section("Hivernage", listOf("Il est obligatoire, environ de mi-novembre à fin février, entre 5 et 10 °C.")),
            Section("Nid", listOf(
                "La colonie reste modeste : quelques centaines à 2 000 ouvrières.",
                "Les ouvrières sont rapides : ouvre l'aire de chasse avec prudence.",
            )),
        ),
        feed = 0 to 3, water = 14 to 7, hibFrom = 11 to 15, hibTo = 3 to 1,
    )

    val crematogaster = sheet(
        "crematogaster", "Crematogaster scutellaris", "Fourmi à tête rouge", "Facile",
        "Fourmi méditerranéenne bicolore (tête rouge, corps noir), qui lève son abdomen en cœur quand elle est dérangée. Très active.",
        listOf(
            "Reine" to "8 à 10 mm", "Ouvrières" to "3 à 5 mm",
            "Température" to "24 à 28 °C", "Hivernage" to "Conseillé, 10 à 15 °C",
            "Fondation" to "Claustrale", "Essaimage" to "Septembre à octobre",
        ),
        listOf(
            Section("Chaleur", listOf("Elle aime la chaleur : 24-28 °C sur une partie du nid.")),
            Section("Humidité", listOf("Il faut une humidité moyenne. Elle niche naturellement dans le bois.")),
            Section("Nourriture", listOf(
                "Elle est très friande de sucre (miel dilué, eau sucrée) et a aussi besoin de petits insectes.",
                "En colonie, nourris 2 à 3 fois par semaine.",
            )),
            Section("Fondation", listOf(
                "La fondation est claustrale : ne la nourris pas avant les premières ouvrières.",
                "Les premières ouvrières arrivent en 6 à 8 semaines environ. Les nymphes sont nues.",
            )),
            Section("Hivernage", listOf("Il est conseillé, environ de décembre à février, entre 10 et 15 °C.")),
            Section("Nid", listOf(
                "Elle ronge le bois et le liège : préfère l'acrylique ou le ytong.",
                "Elle est petite et grimpe partout : un antifuite est indispensable.",
            )),
        ),
        feed = 0 to 3, water = 14 to 7, hibFrom = 12 to 1, hibTo = 2 to 15,
    )

    val all = listOf(messor, lasius, camponotus, pheidole, tetramorium, myrmica, formica, crematogaster)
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
        "Nymphes" to "Elles deviennent des ouvrières en 2 à 3 semaines environ. Chez Lasius, Formica et Camponotus, elles sont dans un cocon ; chez Messor, Pheidole, Tetramorium, Myrmica et Crematogaster, elles sont nues.",
        "Nanitiques" to "Ce sont les premières ouvrières, plus petites que les suivantes. C'est à partir de là qu'on commence à nourrir (sauf espèces semi-claustrales comme Myrmica, nourries dès le début).",
        "Colonie" to "La croissance s'accélère. On passe au nid quand le tube devient trop petit ou que son eau s'épuise.",
    )
}
