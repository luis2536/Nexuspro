package com.example.data.model

enum class GovernmentLevel(
    val code: String,
    val label: String,
    val scopeTitle: String,
    val requiresProLicense: Boolean
) {
    ALCALDE(
        code = "ALCALDE",
        label = "Alcalde",
        scopeTitle = "Gobierno Municipal (LOPPM)",
        requiresProLicense = false
    ),
    GOBERNADOR(
        code = "GOBERNADOR",
        label = "Gobernador",
        scopeTitle = "Ejecutivo Estadal • Municipios",
        requiresProLicense = true
    ),
    PRESIDENTE(
        code = "PRESIDENTE",
        label = "Presidente",
        scopeTitle = "Comando Nacional • 24 Entidades",
        requiresProLicense = true
    );

    companion object {
        fun fromCode(code: String): GovernmentLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ALCALDE
    }
}

data class VenezuelaMunicipality(
    val id: String,
    val name: String,
    val stateId: String,
    val capitalParish: String,
    val lat: Double,
    val lng: Double,
    val populationEst: Int
)

data class VenezuelaState(
    val id: String,
    val name: String,
    val capital: String,
    val region: String,
    val lat: Double,
    val lng: Double,
    val municipalities: List<VenezuelaMunicipality>
)

object VenezuelaTerritoryData {
    val STATES: List<VenezuelaState> = listOf(
        VenezuelaState(
            id = "distrito_capital",
            name = "Distrito Capital",
            capital = "Caracas",
            region = "Capital",
            lat = 10.5061,
            lng = -66.9146,
            municipalities = listOf(
                VenezuelaMunicipality("libertador_dc", "Libertador", "distrito_capital", "Catedral / Caracas", 10.5061, -66.9146, 2089012)
            )
        ),
        VenezuelaState(
            id = "miranda",
            name = "Miranda",
            capital = "Los Teques",
            region = "Capital",
            lat = 10.3445,
            lng = -67.0433,
            municipalities = listOf(
                VenezuelaMunicipality("chacao", "Chacao", "miranda", "Chacao", 10.4958, -66.8535, 71845),
                VenezuelaMunicipality("sucre_mir", "Sucre (Petare)", "miranda", "Petare", 10.4783, -66.8012, 650100),
                VenezuelaMunicipality("baruta", "Baruta", "miranda", "Nuestra Sra. del Rosario", 10.4333, -66.8764, 342000),
                VenezuelaMunicipality("el_hatillo", "El Hatillo", "miranda", "Santa Rosalía de Palermo", 10.4242, -66.8264, 86200),
                VenezuelaMunicipality("guaicaipuro", "Guaicaipuro", "miranda", "Los Teques", 10.3445, -67.0433, 295400),
                VenezuelaMunicipality("plaza", "Plaza", "miranda", "Guarenas", 10.4703, -66.6194, 218000),
                VenezuelaMunicipality("zamora_mir", "Zamora", "miranda", "Guatire", 10.4767, -66.5425, 198000)
            )
        ),
        VenezuelaState(
            id = "la_guaira",
            name = "La Guaira",
            capital = "La Guaira",
            region = "Capital",
            lat = 10.5990,
            lng = -66.9331,
            municipalities = listOf(
                VenezuelaMunicipality("vargas", "Vargas", "la_guaira", "La Guaira / Maiquetía", 10.5990, -66.9331, 385000)
            )
        ),
        VenezuelaState(
            id = "aragua",
            name = "Aragua",
            capital = "Maracay",
            region = "Central",
            lat = 10.2469,
            lng = -67.5958,
            municipalities = listOf(
                VenezuelaMunicipality("girardot", "Girardot", "aragua", "Maracay", 10.2469, -67.5958, 465000),
                VenezuelaMunicipality("santiago_marino", "Santiago Mariño", "aragua", "Turmero", 10.2286, -67.4742, 224000),
                VenezuelaMunicipality("mbi", "Mario Briceño Iragorry", "aragua", "El Limón", 10.3056, -67.6328, 118000),
                VenezuelaMunicipality("jose_felix_ribas", "José Félix Ribas", "aragua", "La Victoria", 10.2278, -67.3333, 175000)
            )
        ),
        VenezuelaState(
            id = "carabobo",
            name = "Carabobo",
            capital = "Valencia",
            region = "Central",
            lat = 10.1620,
            lng = -68.0077,
            municipalities = listOf(
                VenezuelaMunicipality("valencia", "Valencia", "carabobo", "Catedral / Valencia", 10.1620, -68.0077, 945000),
                VenezuelaMunicipality("naguanagua", "Naguanagua", "carabobo", "Naguanagua", 10.2581, -68.0125, 192000),
                VenezuelaMunicipality("san_diego", "San Diego", "carabobo", "San Diego", 10.2564, -67.9539, 125000),
                VenezuelaMunicipality("puerto_cabello", "Puerto Cabello", "carabobo", "Unión / Puerto Cabello", 10.4731, -68.0125, 224000),
                VenezuelaMunicipality("guacara", "Guacara", "carabobo", "Guacara", 10.2261, -67.8772, 205000)
            )
        ),
        VenezuelaState(
            id = "zulia",
            name = "Zulia",
            capital = "Maracaibo",
            region = "Zuliana",
            lat = 10.6427,
            lng = -71.6125,
            municipalities = listOf(
                VenezuelaMunicipality("maracaibo", "Maracaibo", "zulia", "Bolívar / Maracaibo", 10.6427, -71.6125, 1650000),
                VenezuelaMunicipality("san_francisco", "San Francisco", "zulia", "San Francisco", 10.5625, -71.6375, 515000),
                VenezuelaMunicipality("cabimas", "Cabimas", "zulia", "Ambrosio / Cabimas", 10.3910, -71.4450, 310000),
                VenezuelaMunicipality("lagunillas", "Lagunillas", "zulia", "Ciudad Ojeda", 10.2000, -71.3083, 240000),
                VenezuelaMunicipality("mara", "Mara", "zulia", "San Rafael de El Moján", 10.9614, -71.7278, 228000)
            )
        ),
        VenezuelaState(
            id = "lara",
            name = "Lara",
            capital = "Barquisimeto",
            region = "Centro-Occidental",
            lat = 10.0678,
            lng = -69.3467,
            municipalities = listOf(
                VenezuelaMunicipality("iribarren", "Iribarren", "lara", "Barquisimeto", 10.0678, -69.3467, 1180000),
                VenezuelaMunicipality("palavecino", "Palavecino", "lara", "Cabudare", 10.0258, -69.2597, 204000),
                VenezuelaMunicipality("torres", "Torres", "lara", "Carora", 10.1753, -70.0819, 212000),
                VenezuelaMunicipality("moran", "Morán", "lara", "El Tocuyo", 9.7867, -69.7931, 148000)
            )
        ),
        VenezuelaState(
            id = "anzoategui",
            name = "Anzoátegui",
            capital = "Barcelona",
            region = "Nor-Oriental",
            lat = 10.1362,
            lng = -64.6862,
            municipalities = listOf(
                VenezuelaMunicipality("simon_bolivar_anz", "Simón Bolívar", "anzoategui", "Barcelona", 10.1362, -64.6862, 485000),
                VenezuelaMunicipality("sotillo", "Juan Antonio Sotillo", "anzoategui", "Puerto La Cruz", 10.2147, -64.6331, 298000),
                VenezuelaMunicipality("urbaneja", "Diego Bautista Urbaneja", "anzoategui", "Lechería", 10.1972, -64.6956, 54000),
                VenezuelaMunicipality("simon_rodriguez", "Simón Rodríguez", "anzoategui", "El Tigre", 8.8875, -64.2611, 215000)
            )
        ),
        VenezuelaState(
            id = "bolivar",
            name = "Bolívar",
            capital = "Ciudad Bolívar",
            region = "Guayana",
            lat = 8.1292,
            lng = -63.5409,
            municipalities = listOf(
                VenezuelaMunicipality("caroni", "Caroní", "bolivar", "Ciudad Guayana / Puerto Ordaz", 8.2969, -62.7417, 890000),
                VenezuelaMunicipality("angostura_orinoco", "Angostura del Orinoco", "bolivar", "Ciudad Bolívar", 8.1292, -63.5409, 412000),
                VenezuelaMunicipality("piar", "Piar", "bolivar", "Upata", 8.0167, -62.4000, 128000)
            )
        ),
        VenezuelaState(
            id = "tachira",
            name = "Táchira",
            capital = "San Cristóbal",
            region = "Andes",
            lat = 7.7669,
            lng = -72.2250,
            municipalities = listOf(
                VenezuelaMunicipality("san_cristobal", "San Cristóbal", "tachira", "San Cristóbal", 7.7669, -72.2250, 315000),
                VenezuelaMunicipality("cardenas", "Cárdenas", "tachira", "Táriba", 7.8189, -72.2253, 145000),
                VenezuelaMunicipality("bolivar_tac", "Bolívar", "tachira", "San Antonio del Táchira", 7.8147, -72.4431, 76000),
                VenezuelaMunicipality("junin", "Junín", "tachira", "Rubio", 7.7014, -72.3556, 98000)
            )
        ),
        VenezuelaState(
            id = "merida",
            name = "Mérida",
            capital = "Mérida",
            region = "Andes",
            lat = 8.5978,
            lng = -71.1444,
            municipalities = listOf(
                VenezuelaMunicipality("libertador_mer", "Libertador", "merida", "Mérida", 8.5978, -71.1444, 285000),
                VenezuelaMunicipality("campo_elias", "Campo Elías", "merida", "Ejido", 8.5469, -71.2408, 122000),
                VenezuelaMunicipality("alberto_adriani", "Alberto Adriani", "merida", "El Vigía", 8.6136, -71.6531, 165000)
            )
        ),
        VenezuelaState(
            id = "trujillo",
            name = "Trujillo",
            capital = "Trujillo",
            region = "Andes",
            lat = 9.3667,
            lng = -70.4333,
            municipalities = listOf(
                VenezuelaMunicipality("valera", "Valera", "trujillo", "Valera", 9.3178, -70.6036, 175000),
                VenezuelaMunicipality("trujillo_mun", "Trujillo", "trujillo", "Trujillo", 9.3667, -70.4333, 72000),
                VenezuelaMunicipality("bocono", "Boconó", "trujillo", "Boconó", 9.2533, -70.2519, 108000)
            )
        ),
        VenezuelaState(
            id = "falcon",
            name = "Falcón",
            capital = "Santa Ana de Coro",
            region = "Centro-Occidental",
            lat = 11.4045,
            lng = -69.6734,
            municipalities = listOf(
                VenezuelaMunicipality("miranda_fal", "Miranda", "falcon", "Coro", 11.4045, -69.6734, 248000),
                VenezuelaMunicipality("carirubana", "Carirubana", "falcon", "Punto Fijo", 11.6956, -70.1994, 295000),
                VenezuelaMunicipality("silva", "Silva", "falcon", "Tucacas", 10.7903, -68.3256, 48000)
            )
        ),
        VenezuelaState(
            id = "monagas",
            name = "Monagas",
            capital = "Maturín",
            region = "Nor-Oriental",
            lat = 9.7457,
            lng = -63.1832,
            municipalities = listOf(
                VenezuelaMunicipality("maturin", "Maturín", "monagas", "Maturín", 9.7457, -63.1832, 560000),
                VenezuelaMunicipality("ezequiel_zamora_mon", "Ezequiel Zamora", "monagas", "Punta de Mata", 9.6908, -63.6114, 78000),
                VenezuelaMunicipality("caripe", "Caripe", "monagas", "Caripe", 10.1711, -63.5050, 42000)
            )
        ),
        VenezuelaState(
            id = "sucre",
            name = "Sucre",
            capital = "Cumaná",
            region = "Nor-Oriental",
            lat = 10.4539,
            lng = -64.1825,
            municipalities = listOf(
                VenezuelaMunicipality("sucre_suc", "Sucre", "sucre", "Cumaná", 10.4539, -64.1825, 412000),
                VenezuelaMunicipality("bermudez", "Bermúdez", "sucre", "Carúpano", 10.6678, -63.2581, 168000)
            )
        ),
        VenezuelaState(
            id = "nueva_esparta",
            name = "Nueva Esparta",
            capital = "La Asunción",
            region = "Insular",
            lat = 11.0333,
            lng = -63.8628,
            municipalities = listOf(
                VenezuelaMunicipality("marino", "Mariño", "nueva_esparta", "Porlamar", 10.9578, -63.8492, 128000),
                VenezuelaMunicipality("maneiro", "Maneiro", "nueva_esparta", "Pampatar", 10.9964, -63.7972, 62000),
                VenezuelaMunicipality("arismendi_ne", "Arismendi", "nueva_esparta", "La Asunción", 11.0333, -63.8628, 36000)
            )
        ),
        VenezuelaState(
            id = "guarico",
            name = "Guárico",
            capital = "San Juan de los Morros",
            region = "Llanos",
            lat = 9.9115,
            lng = -67.3538,
            municipalities = listOf(
                VenezuelaMunicipality("roscio", "Juan Germán Roscio", "guarico", "San Juan de los Morros", 9.9115, -67.3538, 162000),
                VenezuelaMunicipality("infante", "Leonardo Infante", "guarico", "Valle de la Pascua", 9.2156, -66.0072, 145000),
                VenezuelaMunicipality("miranda_gua", "Francisco de Miranda", "guarico", "Calabozo", 8.9242, -67.4292, 168000)
            )
        ),
        VenezuelaState(
            id = "portuguesa",
            name = "Portuguesa",
            capital = "Guanare",
            region = "Centro-Occidental",
            lat = 9.0418,
            lng = -69.7421,
            municipalities = listOf(
                VenezuelaMunicipality("guanare", "Guanare", "portuguesa", "Guanare", 9.0418, -69.7421, 224000),
                VenezuelaMunicipality("paez_por", "Páez", "portuguesa", "Acarigua", 9.5542, -69.1956, 218000),
                VenezuelaMunicipality("araure", "Araure", "portuguesa", "Araure", 9.5700, -69.2147, 178000)
            )
        ),
        VenezuelaState(
            id = "barinas",
            name = "Barinas",
            capital = "Barinas",
            region = "Llanos",
            lat = 8.6226,
            lng = -70.2075,
            municipalities = listOf(
                VenezuelaMunicipality("barinas_mun", "Barinas", "barinas", "Barinas", 8.6226, -70.2075, 410000),
                VenezuelaMunicipality("pedraza", "Pedraza", "barinas", "Ciudad Bolivia", 8.3531, -70.5736, 76000)
            )
        ),
        VenezuelaState(
            id = "yaracuy",
            name = "Yaracuy",
            capital = "San Felipe",
            region = "Centro-Occidental",
            lat = 10.3399,
            lng = -68.7425,
            municipalities = listOf(
                VenezuelaMunicipality("san_felipe", "San Felipe", "yaracuy", "San Felipe", 10.3399, -68.7425, 132000),
                VenezuelaMunicipality("independencia_yar", "Independencia", "yaracuy", "Independencia", 10.3350, -68.7580, 68000),
                VenezuelaMunicipality("pena", "Peña", "yaracuy", "Yaritagua", 10.0806, -69.1242, 112000)
            )
        ),
        VenezuelaState(
            id = "cojedes",
            name = "Cojedes",
            capital = "San Carlos",
            region = "Central",
            lat = 9.6612,
            lng = -68.5827,
            municipalities = listOf(
                VenezuelaMunicipality("ezequiel_zamora_coj", "Ezequiel Zamora", "cojedes", "San Carlos", 9.6612, -68.5827, 128000),
                VenezuelaMunicipality("tinaquillo", "Tinaquillo", "cojedes", "Tinaquillo", 9.9186, -68.3047, 114000)
            )
        ),
        VenezuelaState(
            id = "apure",
            name = "Apure",
            capital = "San Fernando de Apure",
            region = "Llanos",
            lat = 7.8878,
            lng = -67.4724,
            municipalities = listOf(
                VenezuelaMunicipality("san_fernando", "San Fernando", "apure", "San Fernando de Apure", 7.8878, -67.4724, 194000),
                VenezuelaMunicipality("paez_apu", "Páez", "apure", "Guasdualito", 7.2439, -70.7325, 118000)
            )
        ),
        VenezuelaState(
            id = "amazonas",
            name = "Amazonas",
            capital = "Puerto Ayacucho",
            region = "Guayana",
            lat = 5.6639,
            lng = -67.6236,
            municipalities = listOf(
                VenezuelaMunicipality("atures", "Atures", "amazonas", "Puerto Ayacucho", 5.6639, -67.6236, 132000),
                VenezuelaMunicipality("atabapo", "Atabapo", "amazonas", "San Fernando de Atabapo", 4.0456, -67.6994, 14000)
            )
        ),
        VenezuelaState(
            id = "delta_amacuro",
            name = "Delta Amacuro",
            capital = "Tucupita",
            region = "Guayana",
            lat = 9.0581,
            lng = -62.0500,
            municipalities = listOf(
                VenezuelaMunicipality("tucupita", "Tucupita", "delta_amacuro", "Tucupita", 9.0581, -62.0500, 125000),
                VenezuelaMunicipality("casacoima", "Casacoima", "delta_amacuro", "Sierra Imataca", 8.4369, -62.4264, 34000)
            )
        )
    )

    fun findState(stateId: String): VenezuelaState =
        STATES.firstOrNull { it.id == stateId } ?: STATES[1] // Miranda default

    fun findMunicipality(stateId: String, municipalityId: String): VenezuelaMunicipality {
        val state = findState(stateId)
        return state.municipalities.firstOrNull { it.id == municipalityId } ?: state.municipalities.first()
    }

    fun allMunicipalitiesCount(): Int = STATES.sumOf { it.municipalities.size }
}
