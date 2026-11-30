package com.example.data.local

object LoppmSeeder {

    fun seedDepartments(): List<MunicipalDepartmentEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            // 4 Órganos Principales del Poder Público Municipal (Art. 75 LOPPM) + 2 Auxiliares + 8 Direcciones Ejecutivas
            MunicipalDepartmentEntity(
                id = "dept_alcalde",
                code = "LOPPM-01",
                name = "Despacho del Alcalde y Secretaría General",
                loppmBranch = "EJECUTIVO",
                legalBasis = "Arts. 75, 84 y 88 LOPPM",
                headName = "Alcalde / Despacho Ejecutivo",
                headTitle = "Primera Autoridad Civil y Política",
                staffCount = 14,
                allocatedBudgetUsd = 28500.0,
                executedBudgetUsd = 19200.0,
                kpiScorePct = 88,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Gobernar y administrar la Hacienda Municipal, dictar decretos/pautas, promulgar ordenanzas en Gaceta y coordinar a todas las direcciones.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_concejo",
                code = "LOPPM-02",
                name = "Concejo Municipal (Cámara Edilicia)",
                loppmBranch = "DELIBERANTE",
                legalBasis = "Arts. 75 y 92–103 LOPPM",
                headName = "Concejal Presidente de Cámara",
                headTitle = "Órgano Legislativo Municipal",
                staffCount = 18,
                allocatedBudgetUsd = 16000.0,
                executedBudgetUsd = 11400.0,
                kpiScorePct = 84,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Sancionar Ordenanzas Municipales, aprobar el Presupuesto Anual, autorizar créditos adicionales y ejercer control político al Ejecutivo.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_contraloria",
                code = "LOPPM-03",
                name = "Contraloría Municipal",
                loppmBranch = "CONTROL_FISCAL",
                legalBasis = "Arts. 75 y 104–109 LOPPM",
                headName = "Dra. Mirna Castellanos",
                headTitle = "Contralora Municipal (Autonomía Funcional)",
                staffCount = 11,
                allocatedBudgetUsd = 12500.0,
                executedBudgetUsd = 8900.0,
                kpiScorePct = 91,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Auditar ingresos, gastos, licitaciones y bienes municipales bajo el Sistema Nacional de Control Fiscal; emitir reparos o solvencias.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_clpp",
                code = "LOPPM-04",
                name = "CLPP • Consejo Local de Planificación Pública",
                loppmBranch = "PLANIFICACION",
                legalBasis = "Arts. 75 y 110–113 LOPPM / Ley CLPP",
                headName = "Sala Técnica CLPP & Voceros Comunales",
                headTitle = "Preside el Alcalde + Comunas y Concejales",
                staffCount = 9,
                allocatedBudgetUsd = 22000.0,
                executedBudgetUsd = 15800.0,
                kpiScorePct = 79,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Formular el Plan Municipal de Desarrollo y distribuir proyectos de inversión comunitaria mediante Presupuesto Participativo.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_sindicatura",
                code = "LOPPM-05",
                name = "Sindicatura Municipal (Consultoría Jurídica)",
                loppmBranch = "AUXILIAR",
                legalBasis = "Arts. 116–122 LOPPM",
                headName = "Abg. Ricardo Mendoza",
                headTitle = "Síndico Procurador Municipal",
                staffCount = 7,
                allocatedBudgetUsd = 9800.0,
                executedBudgetUsd = 6700.0,
                kpiScorePct = 86,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Representar y defender judicialmente al Municipio, dictaminar contratos/ordenanzas y actuar como Fiscal de Hacienda.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_cronista",
                code = "LOPPM-06",
                name = "Oficina del Cronista Oficial y Archivo Histórico",
                loppmBranch = "AUXILIAR",
                legalBasis = "Arts. 114–115 y 123 LOPPM",
                headName = "Prof. Ernesto Valdivieso",
                headTitle = "Cronista Oficial del Municipio",
                staffCount = 4,
                allocatedBudgetUsd = 4200.0,
                executedBudgetUsd = 2900.0,
                kpiScorePct = 90,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Resguardar la memoria histórica local, Gaceta Municipal, actas patrimoniales y acervo cultural parroquial.",
                updatedAt = now
            ),
            // 8 Direcciones Ejecutivas y Operativas de la Alcaldía
            MunicipalDepartmentEntity(
                id = "dept_hacienda",
                code = "DIR-01",
                name = "Dirección de Hacienda y Administración Tributaria",
                loppmBranch = "DIRECCION",
                legalBasis = "Título V LOPPM (Arts. 124–215)",
                headName = "Lcdo. Adrián Tovar",
                headTitle = "Director de Hacienda / SATRIM",
                staffCount = 24,
                allocatedBudgetUsd = 34000.0,
                executedBudgetUsd = 26400.0,
                kpiScorePct = 89,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Recaudar Patente de Industria y Comercio, Inmuebles Urbanos, Vehículos, Propaganda, Tasas y administrar dozavos del Situado.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_presupuesto",
                code = "DIR-02",
                name = "Dirección de Presupuesto, Tesorería y Contabilidad",
                loppmBranch = "DIRECCION",
                legalBasis = "Arts. 228–252 LOPPM (Sistema Presupuestario)",
                headName = "Econ. Valeria Suárez",
                headTitle = "Directora de Administración y Finanzas",
                staffCount = 15,
                allocatedBudgetUsd = 42000.0,
                executedBudgetUsd = 35100.0,
                kpiScorePct = 82,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Controlar equilibrio fiscal, emitir órdenes de pago de nómina y contratistas, y conciliar cuentas en Bolívares y Divisas BCV.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_servicios",
                code = "DIR-03",
                name = "Dirección de Servicios Públicos y Aseo Urbano",
                loppmBranch = "DIRECCION",
                legalBasis = "Art. 56 Num. 2 LOPPM (Competencias Propias)",
                headName = "Ing. Marcos Villalobos",
                headTitle = "Director de Servicios Públicos",
                staffCount = 49,
                allocatedBudgetUsd = 58000.0,
                executedBudgetUsd = 47200.0,
                kpiScorePct = 68,
                operationalStatus = "ALERTA",
                maneuverProtocol = "Operar flota de compactadoras de basura, barrido vial, mantenimiento de alumbrado LED, mercados y cementerios por sector.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_obras",
                code = "DIR-04",
                name = "Dirección de Obras Públicas, Vialidad y Transporte",
                loppmBranch = "DIRECCION",
                legalBasis = "Art. 56 Num. 2.b y 2.c LOPPM",
                headName = "Ing. Sofía Zambrano",
                headTitle = "Directora de Ingeniería y Obras",
                staffCount = 33,
                allocatedBudgetUsd = 75000.0,
                executedBudgetUsd = 54600.0,
                kpiScorePct = 71,
                operationalStatus = "ALERTA",
                maneuverProtocol = "Ejecutar plan de bacheo/asfaltado, muros de contención, acueductos vecinales, drenajes pluviales y señalización vial.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_catastro",
                code = "DIR-05",
                name = "Dirección de Desarrollo Urbano, Catastro y Ejidos",
                loppmBranch = "DIRECCION",
                legalBasis = "Arts. 56 Num. 2.a y 147 LOPPM",
                headName = "Arq. Gabriela Ochoa",
                headTitle = "Directora de Catastro y Planeamiento",
                staffCount = 14,
                allocatedBudgetUsd = 14500.0,
                executedBudgetUsd = 9200.0,
                kpiScorePct = 81,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Actualizar cédulas catastrales, zonificación urbana, permisos de construcción y resguardo de terrenos ejidos.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_social",
                code = "DIR-06",
                name = "Dirección de Desarrollo Social, Vivienda y 1x10",
                loppmBranch = "DIRECCION",
                legalBasis = "Arts. 56 Num. 2.e y 259 LOPPM",
                headName = "Coord. Rafael Quintero",
                headTitle = "Director de Atención Ciudadana y Censo",
                staffCount = 26,
                allocatedBudgetUsd = 39000.0,
                executedBudgetUsd = 31400.0,
                kpiScorePct = 77,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Gestionar casos 1x10 del Buen Gobierno, censo habitacional por parroquia, Plan Techo Seguro, salud primaria y deporte.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_policia",
                code = "DIR-07",
                name = "Policía Municipal y Protección Civil (IAPM/PC)",
                loppmBranch = "DIRECCION",
                legalBasis = "Art. 56 Num. 2.g LOPPM / Ley Servicio Policía",
                headName = "Com. Héctor Delgado",
                headTitle = "Director de Seguridad Ciudadana y Riesgos",
                staffCount = 38,
                allocatedBudgetUsd = 44000.0,
                executedBudgetUsd = 33500.0,
                kpiScorePct = 85,
                operationalStatus = "ACTIVO",
                maneuverProtocol = "Patrullaje preventivo por cuadrantes de paz, control vial, mitigación de riesgos por lluvias y respuesta ante emergencias.",
                updatedAt = now
            ),
            MunicipalDepartmentEntity(
                id = "dept_rrhh_almacen",
                code = "DIR-08",
                name = "Dirección de Talento Humano, Bienes y Almacén",
                loppmBranch = "DIRECCION",
                legalBasis = "Arts. 131–137 y 235 LOPPM",
                headName = "Lcda. Dayana Briceño",
                headTitle = "Directora de RRHH y Bienes Municipales",
                staffCount = 19,
                allocatedBudgetUsd = 26000.0,
                executedBudgetUsd = 19800.0,
                kpiScorePct = 74,
                operationalStatus = "ALERTA",
                maneuverProtocol = "Controlar asistencia GPS en campo, liquidación de nómina USD/Bs, dotación EPP y auditoría de stock en Almacén Central.",
                updatedAt = now
            )
        )
    }

    fun seedTreasuryEntries(): List<MunicipalTreasuryEntryEntity> {
        val now = System.currentTimeMillis()
        val rate = 45.50
        return listOf(
            MunicipalTreasuryEntryEntity(
                id = "trs_1",
                entryType = "INGRESO_TRIBUTARIO",
                taxCategory = "Actividades Económicas (Patente)",
                departmentCode = "DIR-01",
                sectorName = "Parroquia Chacao Norte",
                description = "Liquidación quincenal declarada por comercios e industrias",
                amountUsd = 42800.0,
                amountBs = 42800.0 * rate,
                exchangeRate = rate,
                status = "RECAUDADO",
                legalRef = "Art. 205 LOPPM",
                createdAt = now - 86_400_000L
            ),
            MunicipalTreasuryEntryEntity(
                id = "trs_2",
                entryType = "SITUADO_CONSTITUCIONAL",
                taxCategory = "Situado Constitucional (Dozavo)",
                departmentCode = "DIR-02",
                sectorName = "Todo el Municipio",
                description = "Transferencia intergubernamental mensual para inversión y gasto",
                amountUsd = 68500.0,
                amountBs = 68500.0 * rate,
                exchangeRate = rate,
                status = "RECAUDADO",
                legalRef = "Art. 167 CRBV / Art. 138 LOPPM",
                createdAt = now - 172_800_000L
            ),
            MunicipalTreasuryEntryEntity(
                id = "trs_3",
                entryType = "INGRESO_TRIBUTARIO",
                taxCategory = "Inmuebles Urbanos y Catastro",
                departmentCode = "DIR-05",
                sectorName = "Casco Central • Catedral",
                description = "Recaudación derecho de frente y solvencias catastrales",
                amountUsd = 14950.0,
                amountBs = 14950.0 * rate,
                exchangeRate = rate,
                status = "RECAUDADO",
                legalRef = "Art. 174 LOPPM",
                createdAt = now - 43_200_000L
            ),
            MunicipalTreasuryEntryEntity(
                id = "trs_4",
                entryType = "INGRESO_TRIBUTARIO",
                taxCategory = "Vehículos y Propaganda Comercial",
                departmentCode = "DIR-01",
                sectorName = "Zona Industrial La Urbina",
                description = "Patente vehicular flotas comerciales y vallas publicitarias",
                amountUsd = 11200.0,
                amountBs = 11200.0 * rate,
                exchangeRate = rate,
                status = "RECAUDADO",
                legalRef = "Arts. 193 y 202 LOPPM",
                createdAt = now - 28_800_000L
            ),
            MunicipalTreasuryEntryEntity(
                id = "trs_5",
                entryType = "EGRESO_OBRA",
                taxCategory = "Inversión Obras Públicas (CLPP)",
                departmentCode = "DIR-04",
                sectorName = "Comuna Petare Sur • Mesuca",
                description = "Desembolso parcial muro de contención y tubería matriz",
                amountUsd = 28400.0,
                amountBs = 28400.0 * rate,
                exchangeRate = rate,
                status = "EJECUTADO",
                legalRef = "Art. 111 LOPPM / Presupuesto Participativo",
                createdAt = now - 21_600_000L
            ),
            MunicipalTreasuryEntryEntity(
                id = "trs_6",
                entryType = "EGRESO_NOMINA",
                taxCategory = "Nómina Cuadrillas y Personal Fijo",
                departmentCode = "DIR-08",
                sectorName = "Todo el Municipio",
                description = "Liquidación quincenal de personal operativo y supervisores",
                amountUsd = 24600.0,
                amountBs = 24600.0 * rate,
                exchangeRate = rate,
                status = "EJECUTADO",
                legalRef = "Art. 240 LOPPM",
                createdAt = now - 14_400_000L
            ),
            MunicipalTreasuryEntryEntity(
                id = "trs_7",
                entryType = "EGRESO_OBRA",
                taxCategory = "Combustible y Flota Aseo Urbano",
                departmentCode = "DIR-03",
                sectorName = "Parroquia El Valle • Los Jardines",
                description = "Operatividad compactadoras #01–#06 y reposición luminarias",
                amountUsd = 19800.0,
                amountBs = 19800.0 * rate,
                exchangeRate = rate,
                status = "COMPROMETIDO",
                legalRef = "Art. 56 LOPPM",
                createdAt = now - 7_200_000L
            )
        )
    }

    fun seedOrdinances(): List<MunicipalOrdinanceEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            MunicipalOrdinanceEntity(
                id = "ord_1",
                docType = "ORDENANZA",
                codeNumber = "ORD-2026-004",
                title = "Ordenanza de Impuesto sobre Actividades Económicas y Armonización Tributaria",
                issuingOrgan = "Concejo Municipal",
                sectorScope = "Todo el Municipio",
                status = "VIGENTE",
                summary = "Adecuación de alícuotas según Ley Orgánica de Coordinación y Armonización Tributaria y cobro indexado a Tasa BCV.",
                updatedAt = now - 604_800_000L
            ),
            MunicipalOrdinanceEntity(
                id = "ord_2",
                docType = "DECRETO",
                codeNumber = "DEC-ALC-019",
                title = "Decreto de Contingencia Hidráulica y Priorización de Aseo Urbano",
                issuingOrgan = "Despacho del Alcalde",
                sectorScope = "Comuna Petare Sur • Mesuca",
                status = "VIGENTE",
                summary = "Autoriza despacho inmediato de abrazaderas, retroexcavadora y doble turno nocturno de compactadoras en zonas críticas.",
                updatedAt = now - 86_400_000L
            ),
            MunicipalOrdinanceEntity(
                id = "ord_3",
                docType = "AUDITORIA_CONTRALORIA",
                codeNumber = "CTRL-INF-011",
                title = "Informe de Control Perceptivo sobre Almacén Municipal y Nómina",
                issuingOrgan = "Contraloría Municipal",
                sectorScope = "Almacén Central y RRHH",
                status = "EN_AUDITORIA",
                summary = "Observación preventiva: reponer luminarias LED (22/25 min) y abrazaderas hidráulicas 6\" (4/6 min) para garantizar continuidad.",
                updatedAt = now - 43_200_000L
            ),
            MunicipalOrdinanceEntity(
                id = "ord_4",
                docType = "DICTAMEN_SINDICO",
                codeNumber = "SIND-DIC-007",
                title = "Dictamen Jurídico Convenio de Recolección Industrial La Urbina",
                issuingOrgan = "Sindicatura Municipal",
                sectorScope = "Zona Industrial La Urbina",
                status = "APROBADA",
                summary = "Favorable conforme al Art. 118 LOPPM; validada garantía de fiel cumplimiento y cláusula de tasa de aseo comercial.",
                updatedAt = now - 129_600_000L
            ),
            MunicipalOrdinanceEntity(
                id = "ord_5",
                docType = "ACTA_CLPP",
                codeNumber = "CLPP-PP-026",
                title = "Acta de Presupuesto Participativo: Plan Techo y Vialidad Comunal",
                issuingOrgan = "CLPP • Consejo Local de Planificación",
                sectorScope = "Parroquia El Valle • Los Jardines",
                status = "APROBADA",
                summary = "Aprobada asignación de $3,200 USD para kits de techo seguro y rehabilitación de fachada escolar con contraloría social.",
                updatedAt = now - 172_800_000L
            )
        )
    }

    fun seedInitialAlerts(): List<MunicipalAlertEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            MunicipalAlertEntity(
                id = "alr_seed_1",
                severity = "CRITICA",
                category = "FALLA",
                sectorName = "Comuna Petare Sur • Mesuca",
                departmentName = "Dirección de Servicios Públicos",
                title = "Emergencia Hidráulica + 4 Fallas Abiertas",
                message = "Sector SEC-03 reporta 4 fallas abiertas (tubería matriz 6\") y avance de aseo en 52%. Requiere despacho inmediato.",
                isAcknowledged = false,
                createdAt = now - 1_200_000L
            ),
            MunicipalAlertEntity(
                id = "alr_seed_2",
                severity = "ALTA",
                category = "ALMACEN",
                sectorName = "Almacén Central",
                departmentName = "Dirección de Talento Humano, Bienes y Almacén",
                title = "Stock Crítico en Bóveda Eléctrica e Hidráulica",
                message = "Luminarias LED (22/25) y Abrazaderas 6\" (4/6) están por debajo del mínimo operativo.",
                isAcknowledged = false,
                createdAt = now - 2_400_000L
            ),
            MunicipalAlertEntity(
                id = "alr_seed_3",
                severity = "ALTA",
                category = "ASEO",
                sectorName = "Zona Industrial La Urbina",
                departmentName = "Dirección de Servicios Públicos",
                title = "Atraso en Ruta Compactadora #04 (20%)",
                message = "Zona Industrial La Urbina mantiene estado PENDIENTE en recolección de desechos sólidos.",
                isAcknowledged = false,
                createdAt = now - 3_600_000L
            )
        )
    }
}
