package com.example.data

object VehicleDatabase {
    val vehicleDbMap: Map<String, Map<String, List<String>>> = mapOf(
        "Auto / Sedán / Hatchback" to mapOf(
            "Nissan" to listOf(
                "Versa Sense 1.6L (Gasolina • Man)",
                "Versa Advance / Exclusive 1.6L (Gasolina • CVT)",
                "Sentra Sense 2.0L (Gasolina • Man)",
                "Sentra Advance / SR 2.0L (Gasolina • CVT)",
                "March Sense / Advance 1.6L (Gasolina • Man/Aut)",
                "Altima Advance / SR 2.0T (Gasolina • CVT)",
                "Leaf (Eléctrico • Aut)",
                "Otro"
            ),
            "Chevrolet" to listOf(
                "Aveo LS / LT 1.5L (Gasolina • Man/Aut)",
                "Onix LS / LT / Premier 1.0T (Gasolina • Man/Aut)",
                "Cavalier Turbo 1.3L (Gasolina • Aut)",
                "Spark 1.4L (Gasolina • Man/CVT)",
                "Bolt EUV (Eléctrico • Aut)",
                "Otro"
            ),
            "Volkswagen" to listOf(
                "Jetta Trendline / Comfortline 1.4T (Gasolina • Man/Aut)",
                "Jetta GLI 2.0T (Gasolina • DSG)",
                "Virtus Trendline / Highline 1.6L / 1.0T (Gasolina • Man/Aut)",
                "Vento Startline / Highline 1.6L (Gasolina • Man/Aut)",
                "Polo Track / Highline 1.6L / 1.0T (Gasolina • Man/Aut)",
                "Golf GTI 2.0T (Gasolina • DSG)",
                "ID.4 (Eléctrico • Aut)",
                "Otro"
            ),
            "Toyota" to listOf(
                "Corolla Base / LE 2.0L (Gasolina • CVT)",
                "Corolla LE / XLE 1.8L HEV (Híbrido • CVT)",
                "Yaris Base / S 1.5L (Gasolina • Man/CVT)",
                "Prius Base / Premium 1.8L HEV (Híbrido • CVT)",
                "Camry XLE 2.5L (Gasolina • Aut)",
                "Camry XLE / XSE 2.5L HEV (Híbrido • CVT)",
                "Otro"
            ),
            "Honda" to listOf(
                "Civic i-Style / Touring 1.5T (Gasolina • CVT)",
                "Civic Touring HEV 2.0L (Híbrido • CVT)",
                "City Sport / Prime 1.5L (Gasolina • CVT)",
                "Accord Prime 1.5T (Gasolina • CVT)",
                "Accord Touring HEV 2.0L (Híbrido • CVT)",
                "Otro"
            ),
            "Mazda" to listOf(
                "Mazda 2 i Sport / Signature 1.5L (Gasolina • Man/Aut)",
                "Mazda 2 i Grand Touring MHEV (Híbrido • Aut)",
                "Mazda 3 Sedán / Hatchback 2.5L (Gasolina • Man/Aut)",
                "Mazda 3 Turbo 2.5T (Gasolina • Aut AWD)",
                "Otro"
            ),
            "Kia" to listOf(
                "K3 L / LX / EX 1.6L (Gasolina • Man/Aut)",
                "K3 GT-Line 2.0L (Gasolina • Aut)",
                "Rio LX / EX 1.6L (Gasolina • Man/Aut)",
                "Forte / K4 GT-Line 2.0L / 1.6T (Gasolina • Aut)",
                "EV6 (Eléctrico • Aut)",
                "Otro"
            ),
            "Hyundai" to listOf(
                "Grand i10 GL / GLS 1.2L (Gasolina • Man/Aut)",
                "Elantra GLS / Limited 2.0L (Gasolina • CVT)",
                "Ioniq 5 (Eléctrico • Aut)",
                "Otro"
            ),
            "MG" to listOf(
                "MG5 Style / Excite / Elegance 1.5L (Gasolina • Man/CVT)",
                "MG GT Style / Alpha 1.5T (Gasolina • DCT)",
                "MG3 Excite / Elegance 1.5L (Gasolina • Man/CVT)",
                "MG3 Hybrid+ 1.5L (Híbrido • Aut)",
                "MG4 (Eléctrico • Aut)",
                "Otro"
            ),
            "BYD" to listOf(
                "Dolphin / Dolphin Mini (Eléctrico • Aut)",
                "Seal (Eléctrico • Aut)",
                "King DM-i 1.5L (Híbrido Enchufable • Aut)",
                "Otro"
            ),
            "Mercedes-Benz" to listOf(
                "Clase A A200 / A250 1.3T / 2.0T (Gasolina • DCT)",
                "Clase C C200 / C300 1.5T / 2.0T MHEV (Híbrido • Aut)",
                "CLA CLA200 / CLA250 1.3T / 2.0T (Gasolina • DCT)",
                "Clase E E200 / E300 2.0T MHEV (Híbrido • Aut)",
                "EQE / EQS 350+ / 450+ / 580 (Eléctrico • Aut AWD)",
                "Otro"
            ),
            "Volvo" to listOf(
                "S60 B5 2.0T MHEV (Híbrido • Aut)",
                "S60 T8 Recharge 2.0T PHEV (Híbrido Enchufable • Aut AWD)",
                "S90 B6 / T8 Recharge 2.0T (Híbrido Enchufable • Aut AWD)",
                "Otro"
            ),
            "BMW" to listOf(
                "Serie 1 118i / 128ti / M135i 1.5T / 2.0T (Gasolina • DCT/Aut)",
                "Serie 2 218i / 220i / M240i 1.5T / 3.0T (Gasolina • DCT/Aut)",
                "Serie 3 320i / 330i 2.0T (Gasolina • Aut)",
                "Serie 3 330e 2.0T PHEV (Híbrido Enchufable • Aut)",
                "i4 / i5 eDrive35 / eDrive40 / M50 (Eléctrico • Aut)",
                "Otro"
            ),
            "Audi" to listOf(
                "A1 Sportback 30 / 40 TFSI 1.0T / 2.0T (Gasolina • DSG)",
                "A3 Sedán / Sportback 35 / 40 TFSI 1.4T / 2.0T (Gasolina • Aut/DSG)",
                "A4 / A5 35 / 40 / 45 TFSI 2.0T MHEV (Híbrido • DSG)",
                "Otro"
            ),
            "SEAT / Cupra" to listOf(
                "Ibiza Reference / Style / Excellence 1.6L (Gasolina • Man/Aut)",
                "Ibiza FR 1.0T / 1.6L (Gasolina • Man/DSG)",
                "León Style / FR 1.4T (Gasolina • Aut/DSG)",
                "Cupra León 2.0T 245 / 300 HP (Gasolina • DSG)",
                "Otro"
            ),
            "Renault" to listOf(
                "Kwid Intens / Iconic / Outsider 1.0L (Gasolina • Man)",
                "Kwid E-Tech (Eléctrico • Aut)",
                "Stepway / Logan Intens 1.6L (Gasolina • Man/CVT)",
                "Otro"
            ),
            "Otro" to listOf(
                "Especificar en notas (Gasolina • Man/Aut)",
                "Especificar en notas (Diésel • Man/Aut)",
                "Especificar en notas (Híbrido • Aut/CVT)",
                "Especificar en notas (Híbrido Enchufable • Aut)",
                "Especificar en notas (Eléctrico • Aut)",
                "Otro"
            )
        ),
        "SUV / Camioneta" to mapOf(
            "Nissan" to listOf(
                "Kicks Sense / Advance / Platinum 1.6L (Gasolina • Man/CVT)",
                "Kicks e-Power Advance / Platinum (Híbrido • Aut)",
                "X-Trail Sense / Advance / Platinum 2.5L (Gasolina • CVT)",
                "X-Trail e-Power Platinum (Híbrido • Aut AWD)",
                "Pathfinder Advance / Platinum 3.5L (Gasolina • Aut)",
                "Otro"
            ),
            "Toyota" to listOf(
                "RAV4 LE / XLE / Adventure 2.5L (Gasolina • Aut)",
                "RAV4 Limited HEV 2.5L (Híbrido • CVT AWD)",
                "Highlander Limited HEV 2.5L (Híbrido • CVT)",
                "Corolla Cross LE 2.0L (Gasolina • CVT)",
                "Corolla Cross XLE HEV 1.8L (Híbrido • CVT)",
                "4Runner SR5 / Limited 4.0L (Gasolina • Aut 4x4)",
                "Otro"
            ),
            "Honda" to listOf(
                "CR-V Turbo / Turbo Plus 1.5T (Gasolina • CVT)",
                "CR-V Touring HEV 2.0L (Híbrido • CVT)",
                "HR-V Uniq / Sport / Touring 2.0L (Gasolina • CVT)",
                "Pilot Touring / Black Edition 3.5L (Gasolina • Aut)",
                "Otro"
            ),
            "Mazda" to listOf(
                "CX-3 i / i Sport 2.0L (Gasolina • Aut)",
                "CX-30 i / i Sport / Signature 2.5L / 2.5T (Gasolina • Aut)",
                "CX-5 i Sport / Signature 2.5L / 2.5T (Gasolina • Aut AWD)",
                "CX-50 Signature 2.5T (Gasolina • Aut AWD)",
                "CX-90 Signature 3.3T MHEV (Híbrido • Aut AWD)",
                "Otro"
            ),
            "Chevrolet" to listOf(
                "Tracker LS / LT / Premier 1.2T (Gasolina • Man/Aut)",
                "Captiva LT / Premier 1.5T (Gasolina • CVT)",
                "Equinox RS / Premier 1.5T (Gasolina • Aut)",
                "Equinox EV (Eléctrico • Aut)",
                "Suburban / Tahoe LT / High Country 5.3L / 6.2L (Gasolina • Aut)",
                "Otro"
            ),
            "Volkswagen" to listOf(
                "Taos Trendline / Highline 1.4T (Gasolina • Aut)",
                "Tiguan Trendline / R-Line 1.4T / 2.0T (Gasolina • DSG)",
                "T-Cross Trendline / Highline 1.0T (Gasolina • Aut)",
                "Teramont Highline 2.0T / 3.6L (Gasolina • Aut AWD)",
                "Otro"
            ),
            "Kia" to listOf(
                "Seltos EX / SX / SXL 1.5L / 1.4T (Gasolina • CVT/DCT)",
                "Sportage EX / SXL 2.0L / 2.5L (Gasolina • Aut)",
                "Sportage Hybrid 1.6T (Híbrido • Aut)",
                "Sorento EX / SXL 2.5L / 2.5T (Gasolina • Aut)",
                "Niro EX 1.6L HEV (Híbrido • DCT)",
                "Otro"
            ),
            "Jeep" to listOf(
                "Wrangler Sport / Rubicon 3.6L / 2.0T (Gasolina • Aut 4x4)",
                "Wrangler 4xe 2.0T (Híbrido Enchufable • Aut 4x4)",
                "Grand Cherokee Limited / Overland 3.6L (Gasolina • Aut 4x4)",
                "Grand Cherokee 4xe 2.0T (Híbrido Enchufable • Aut 4x4)",
                "Otro"
            ),
            "BYD" to listOf(
                "Song Plus DM-i 1.5L (Híbrido Enchufable • Aut)",
                "Yuan Plus EV (Eléctrico • Aut)",
                "Tang EV (Eléctrico • Aut AWD)",
                "Otro"
            ),
            "Mercedes-Benz" to listOf(
                "GLA GLA200 / GLA250 1.3T / 2.0T (Gasolina • DCT)",
                "GLB GLB200 / GLB250 1.3T / 2.0T (Gasolina • DCT)",
                "GLC GLC300 / GLC300 Coupé 2.0T MHEV (Híbrido • Aut AWD)",
                "GLE GLE450 / GLE53 3.0T MHEV (Híbrido • Aut AWD)",
                "EQA / EQB / EQE SUV 300 / 350 / 500 (Eléctrico • Aut AWD)",
                "Otro"
            ),
            "Volvo" to listOf(
                "EX30 / EX40 Single / Twin Motor (Eléctrico • Aut AWD)",
                "XC40 B4 2.0T MHEV (Híbrido • Aut)",
                "XC60 B5 / T8 Recharge 2.0T (Híbrido Enchufable • Aut AWD)",
                "XC90 B6 / T8 Recharge 2.0T (Híbrido Enchufable • Aut AWD)",
                "Otro"
            ),
            "BMW" to listOf(
                "X1 / X2 sDrive18i / xDrive20i / M35i (Gasolina • DCT/Aut)",
                "X3 / X4 / X5 sDrive20i / xDrive30i / xDrive40i (Gasolina • Aut AWD)",
                "X3 / X5 xDrive30e / xDrive50e (Híbrido Enchufable • Aut AWD)",
                "iX1 / iX xDrive30 / xDrive40 / xDrive50 (Eléctrico • Aut AWD)",
                "Otro"
            ),
            "Audi" to listOf(
                "Q2 / Q3 35 / 40 TFSI 1.4T / 2.0T (Gasolina • Aut/DSG)",
                "Q5 / Q7 / Q8 45 / 55 TFSI 2.0T / 3.0T MHEV (Híbrido • Aut AWD)",
                "Q8 e-tron / Sportback 55 (Eléctrico • Aut AWD)",
                "Otro"
            ),
            "Renault" to listOf(
                "Kardian Evolution / Techno / Premiere 1.0T (Gasolina • DCT)",
                "Duster Intens / Iconic 1.6L / 1.3T (Gasolina • Man/CVT)",
                "Koleos Intens / Iconic 2.5L (Gasolina • CVT)",
                "Otro"
            ),
            "Peugeot" to listOf(
                "2008 Active / Allure / GT 1.2T (Gasolina • Aut)",
                "3008 Allure / GT 1.6T (Gasolina • Aut)",
                "5008 Allure / GT 1.6T (Gasolina • Aut)",
                "Otro"
            ),
            "Otro" to listOf(
                "Especificar en notas (Gasolina • Man/Aut)",
                "Especificar en notas (Diésel • Man/Aut)",
                "Especificar en notas (Híbrido • Aut/CVT)",
                "Especificar en notas (Híbrido Enchufable • Aut)",
                "Especificar en notas (Eléctrico • Aut)",
                "Otro"
            )
        ),
        "Pickup / Comercial" to mapOf(
            "Nissan" to listOf(
                "NP300 Chasis Cabina 2.5L (Gasolina • Man)",
                "NP300 Estacas / Pick Up 2.5L (Gasolina • Man)",
                "Frontier SE / XE / LE Doble Cabina 2.5L (Gasolina • Man/Aut)",
                "Frontier PRO-4X / Platinum 2.5L TD (Diésel • Aut 4x4)",
                "Urvan Panel / Pasajeros 2.5L (Gasolina • Man)",
                "Urvan Panel / Pasajeros 2.5L TD (Diésel • Man)",
                "Otro"
            ),
            "Toyota" to listOf(
                "Hilux Chasis / Doble Cabina Base 2.7L (Gasolina • Man)",
                "Hilux SR / SRV / DSL 2.8L TD (Diésel • Man/Aut 4x4)",
                "Tacoma SR / Sport / TRD 2.4T (Gasolina • Aut 4x4)",
                "Tacoma i-FORCE MAX 2.4T (Híbrido • Aut 4x4)",
                "Hiace Carga / Pasajeros 3.5L (Gasolina • Man/Aut)",
                "Hiace Carga / Pasajeros 2.8L TD (Diésel • Man)",
                "Otro"
            ),
            "Ford" to listOf(
                "Ranger XL / XLT 2.3T / 2.5L (Gasolina • Man/Aut)",
                "Ranger XLT / Wildtrak 2.0L / 3.0L V6 TD (Diésel • Aut 4x4)",
                "F-150 / Lobo XLT / Lariat / Raptor 3.5T / 5.0L (Gasolina • Aut 4x4)",
                "F-150 PowerBoost 3.5T (Híbrido • Aut 4x4)",
                "Transit Van Carga / Pasajeros 3.5L (Gasolina • Aut)",
                "Transit Van Carga 2.0L TD (Diésel • Man)",
                "Otro"
            ),
            "Chevrolet" to listOf(
                "S10 Max Chasis / Doble Cabina 2.4L (Gasolina • Man)",
                "S10 Max Turbo 2.0T (Gasolina • Aut 4x4)",
                "S10 Max Doble Cabina 2.0L TD (Diésel • Man 4x4)",
                "Silverado / Cheyenne 2.7T / 5.3L / 6.2L (Gasolina • Aut 4x4)",
                "Silverado Duramax 3.0L TD (Diésel • Aut 4x4)",
                "Otro"
            ),
            "RAM" to listOf(
                "RAM 700 SLT / Bighorn / Laramie 1.3L (Gasolina • Man/CVT)",
                "RAM 1200 Tradesman / Laramie 2.4T (Gasolina • Man/Aut)",
                "RAM 1500 Bighorn / Laramie / Rebel 3.6L / 5.7L (Gasolina • Aut 4x4)",
                "RAM 2500 / 4000 Chasis 6.4L HEMI (Gasolina • Aut)",
                "RAM 2500 / 4000 Cummins 6.7L TD (Diésel • Aut 4x4)",
                "Otro"
            ),
            "Volkswagen" to listOf(
                "Saveiro Robust / Extreme 1.6L (Gasolina • Man)",
                "Amarok Highline / Extreme 3.0L V6 TD (Diésel • Aut 4x4)",
                "Crafter Cargo / Pasajeros 2.0L TD (Diésel • Man)",
                "Otro"
            ),
            "Mitsubishi" to listOf(
                "L200 GLX 2.4L (Gasolina • Man)",
                "L200 GLS / GSR 2.4L TD (Diésel • Man/Aut 4x4)",
                "Otro"
            ),
            "Isuzu" to listOf(
                "ELF 100 / 200 / 300 Chasis 3.0L TD (Diésel • Man)",
                "ELF 400 / 500 / 600 Chasis 5.2L TD (Diésel • Man/Aut)",
                "Otro"
            ),
            "Mercedes-Benz" to listOf(
                "Sprinter Carga / Pasajeros 2.0L TD (Diésel • Man/Aut)",
                "eSprinter (Eléctrico • Aut)",
                "Otro"
            ),
            "Otro" to listOf(
                "Especificar en notas (Gasolina • Man/Aut)",
                "Especificar en notas (Diésel • Man/Aut)",
                "Especificar en notas (Gas LP • Man/Aut)",
                "Especificar en notas (Eléctrico • Aut)",
                "Otro"
            )
        ),
        "Motocicleta / Cuatrimoto" to mapOf(
            "Italika" to listOf(
                "FT125 / FT150 / FT180 / FT250 (Gasolina • Man)",
                "DM150 / DM200 / DM250 (Gasolina • Man)",
                "WS150 / WS175 / Vitalia (Gasolina • Aut)",
                "Vort-X 200 / 250 / 300 (Gasolina • Man)",
                "ATV150 / ATV180 / ATV250 (Gasolina • Aut)",
                "Voltium (Eléctrico • Aut)",
                "Otro"
            ),
            "Honda" to listOf(
                "Cargo 150 / Tool 125 / GL150 (Gasolina • Man)",
                "CB125F / CB190R / CBR500R (Gasolina • Man)",
                "XR150L / XR190L / CRF250 (Gasolina • Man)",
                "TRX250 / TRX420 / Rancher (Gasolina • Man/Aut 4x4)",
                "Otro"
            ),
            "Yamaha" to listOf(
                "FZ-S / FZ25 / MT-03 / MT-07 (Gasolina • Man)",
                "R15 / R3 / R6 / R7 (Gasolina • Man)",
                "XTZ125 / XTZ150 / XTZ250 (Gasolina • Man)",
                "NMAX / XMAX / Ray ZR (Gasolina • Aut)",
                "Otro"
            ),
            "Bajaj" to listOf(
                "Pulsar NS125 / NS160 / NS200 / N250 (Gasolina • Man)",
                "Dominar 250 / 400 (Gasolina • Man)",
                "Boxer 150 / Platina 100 / 125 (Gasolina • Man)",
                "Otro"
            ),
            "Suzuki" to listOf(
                "Gixxer 150 / 250 / SF (Gasolina • Man)",
                "GN125 / EN125 / Huracán (Gasolina • Man)",
                "V-Strom 250 / 650 / 1050 (Gasolina • Man)",
                "Otro"
            ),
            "Otro" to listOf(
                "Especificar en notas (Gasolina • Man/Aut)",
                "Especificar en notas (Eléctrico • Aut)",
                "Otro"
            )
        ),
        "Camión / Tractocamión / Autobús" to mapOf(
            "Kenworth" to listOf(
                "T680 / T680 Next Gen Cummins X15 (Diésel • Man/Aut)",
                "T880 / T800 Cummins X15 (Diésel • Man/Aut)",
                "T380 / T480 Paccar PX-7 / PX-9 (Diésel • Man/Aut)",
                "Otro"
            ),
            "Freightliner" to listOf(
                "Cascadia DD13 / DD15 (Diésel • Man/Aut)",
                "M2 106 Cummins ISB / DD8 (Diésel • Man/Aut)",
                "FL 360 Cab-Over (Diésel • Man)",
                "eCascadia (Eléctrico • Aut)",
                "Otro"
            ),
            "International" to listOf(
                "LT / Lonestar Cummins X15 (Diésel • Man/Aut)",
                "MV / HV Cummins B6.7 / L9 (Diésel • Man/Aut)",
                "ProStar / 9400i (Diésel • Man)",
                "Otro"
            ),
            "Hino" to listOf(
                "Serie 300 514 / 616 / 816 (Diésel • Man/Aut)",
                "Serie 300 Hybrid (Híbrido • Aut)",
                "Serie 500 1018 / 1524 / 1727 (Diésel • Man/Aut)",
                "Otro"
            ),
            "Volvo Trucks / Buses" to listOf(
                "VNL 760 / 860 D13 (Diésel • Aut)",
                "FH / FM D13 (Diésel • Aut)",
                "FE / FL D8 (Diésel • Aut)",
                "9800 / B8R Autobús D11 / D13 (Diésel • Aut)",
                "Otro"
            ),
            "Scania" to listOf(
                "Serie R / S V8 / Super (Diésel • Aut)",
                "Serie G Gas (Gas Natural • Aut)",
                "Otro"
            ),
            "Mercedes-Benz" to listOf(
                "Sprinter Pasaje 2.0L TD (Diésel • Man/Aut)",
                "LO 916 / MBO 1018 / 1421 (Diésel • Man/Aut)",
                "OF 1321 / OH 1624 Urbano (Diésel • Man/Aut)",
                "O 500 RS / RSD Foráneo (Diésel • Aut)",
                "Actros / Atego 1726 / 2645 (Diésel • Aut)",
                "Otro"
            ),
            "MAN / Volkswagen Camiones" to listOf(
                "Delivery 9.170 / 11.180 (Diésel • Man/Aut)",
                "Constellation 17.280 / 24.280 / 31.330 (Diésel • Man/Aut)",
                "MAN TGX 26.480 / 28.480 (Diésel • Aut)",
                "Otro"
            ),
            "Otro" to listOf(
                "Especificar en notas (Diésel • Man/Aut)",
                "Especificar en notas (Gas Natural • Aut)",
                "Especificar en notas (Gas LP • Man/Aut)",
                "Especificar en notas (Eléctrico • Aut)",
                "Otro"
            )
        ),
        "Maquinaria Pesada" to mapOf(
            "Caterpillar (CAT)" to listOf(
                "Excavadora 320 / 323 / 336 (Diésel • Hidráulica)",
                "Retroexcavadora 416 / 420 / 430 (Diésel • 4x4)",
                "Cargador Frontal 950 / 966 / 980 (Diésel • Powershift)",
                "Motoconformadora 120 / 140 (Diésel • Powershift)",
                "Bulldozer D6 / D8 (Diésel • Hidrostático)",
                "Minicargador 226 / 236 / 262 (Diésel • Hidrostático)",
                "Otro"
            ),
            "John Deere" to listOf(
                "Retroexcavadora 310 / 410 (Diésel • 4x4)",
                "Excavadora 130G / 210G / 350G (Diésel • Hidráulica)",
                "Cargador Frontal 544 / 644 (Diésel • Powershift)",
                "Tractor Agrícola 5E / 6M / 6R (Diésel • Man/Aut)",
                "Otro"
            ),
            "Komatsu" to listOf(
                "Excavadora PC200 / PC300 (Diésel • Hidráulica)",
                "Excavadora HB215 (Híbrido • Hidráulica)",
                "Cargador Frontal WA380 / WA470 (Diésel • Aut)",
                "Bulldozer D65 / D85 (Diésel • Powershift)",
                "Otro"
            ),
            "Case" to listOf(
                "Retroexcavadora 580N / 580SN (Diésel • 4x4)",
                "Minicargador SR175 / SR210 (Diésel • Hidrostático)",
                "Cargador Frontal 621G / 721G (Diésel • Powershift)",
                "Otro"
            ),
            "JCB" to listOf(
                "Retroexcavadora 3CX / 4CX (Diésel • 4x4)",
                "Manipulador Telescópico 535 / 540 (Diésel • 4x4)",
                "Minicargador (Diésel • Hidrostático)",
                "Otro"
            ),
            "Bobcat" to listOf(
                "Minicargador S570 / S650 / S770 (Diésel • Hidrostático)",
                "Miniexcavadora E35 / E50 (Diésel • Hidráulica)",
                "Otro"
            ),
            "Toyota Montacargas" to listOf(
                "Montacargas Serie 8FGU (Gas LP • Aut)",
                "Montacargas Serie 8FGU (Gasolina • Aut)",
                "Montacargas Serie 8FD (Diésel • Aut)",
                "Montacargas Serie 8FBE (Eléctrico • Aut)",
                "Otro"
            ),
            "Hyster / Yale" to listOf(
                "Montacargas Fortis (Gas LP • Aut)",
                "Montacargas (Diésel • Aut)",
                "Montacargas (Eléctrico • Aut)",
                "Otro"
            ),
            "Genie / JLG" to listOf(
                "Plataforma de Tijera (Eléctrico • Hidráulica)",
                "Brazo Articulado (Diésel • 4x4)",
                "Brazo Articulado (Híbrido • Aut)",
                "Brazo Articulado (Eléctrico • Aut)",
                "Otro"
            ),
            "Otro" to listOf(
                "Especificar en notas (Diésel • Hidráulica/Powershift)",
                "Especificar en notas (Gasolina • Aut)",
                "Especificar en notas (Gas LP • Aut)",
                "Especificar en notas (Eléctrico • Aut)",
                "Especificar en notas (Híbrido • Aut)",
                "Otro"
            )
        )
    )
}
