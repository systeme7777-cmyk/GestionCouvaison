import Foundation

enum Astre: Int, CaseIterable, Identifiable {
    case saturne, jupiter, mars, soleil, venus, mercure, lune, tete, queue
    var id: Int { rawValue }

    var symbole: String { ["♄", "♃", "♂\u{FE0E}", "☉", "♀\u{FE0E}", "☿", "☾", "☊", "☋"][rawValue] }
    var cleNom: String { ["astre_saturne", "astre_jupiter", "astre_mars", "astre_soleil", "astre_venus", "astre_mercure", "astre_lune", "astre_tete", "astre_queue"][rawValue] }
    var nomArabe: String { ["زحل", "مشتري", "مريخ", "شمس", "زهرة", "عطارد", "قمر", "رأس", "ذنب"][rawValue] }
    /// Figures de l'astre (tableau de l'utilisateur ; Youssouf sous Mars, Younous sous Vénus).
    var figures: [Int] { [[10, 8], [3, 2], [1, 7], [15, 9], [12, 14], [16, 11], [4, 5], [6], [13]][rawValue] }

    static func deFigure(_ n: Int) -> Astre { allCases.first { $0.figures.contains(n) }! }
}

enum TypeDignite: String {
    case bayt, sharaf, muthallatha, farah, awj, quwwa, wabal, hubut, hadid, nahs, lays
    var cle: String { "dig_" + rawValue }
    var ton: Ton {
        switch self {
        case .bayt, .sharaf, .muthallatha, .farah, .awj, .quwwa: return .favorable
        case .wabal, .hubut, .hadid, .nahs: return .defavorable
        case .lays: return .neutre
        }
    }
}

struct Dignite: Hashable { let type: TypeDignite; let degre: Int? }

struct Signe: Identifiable {
    let num: Int; let symbole: String; let cleNom: String; let cleElement: String; let cleQualite: String; let element: String
    var id: Int { num }
}

enum Dignites {
    static let signes: [Signe] = [
        Signe(num: 1, symbole: "♈\u{FE0E}", cleNom: "signe_belier", cleElement: "el_feu", cleQualite: "q_mobile", element: "FEU"),
        Signe(num: 2, symbole: "♉\u{FE0E}", cleNom: "signe_taureau", cleElement: "el_terre", cleQualite: "q_fixe", element: "TERRE"),
        Signe(num: 3, symbole: "♊\u{FE0E}", cleNom: "signe_gemeaux", cleElement: "el_air", cleQualite: "q_double", element: "AIR"),
        Signe(num: 4, symbole: "♋\u{FE0E}", cleNom: "signe_cancer", cleElement: "el_eau", cleQualite: "q_mobile", element: "EAU"),
        Signe(num: 5, symbole: "♌\u{FE0E}", cleNom: "signe_lion", cleElement: "el_feu", cleQualite: "q_fixe", element: "FEU"),
        Signe(num: 6, symbole: "♍\u{FE0E}", cleNom: "signe_vierge", cleElement: "el_terre", cleQualite: "q_double", element: "TERRE"),
        Signe(num: 7, symbole: "♎\u{FE0E}", cleNom: "signe_balance", cleElement: "el_air", cleQualite: "q_mobile", element: "AIR"),
        Signe(num: 8, symbole: "♏\u{FE0E}", cleNom: "signe_scorpion", cleElement: "el_eau", cleQualite: "q_fixe", element: "EAU"),
        Signe(num: 9, symbole: "♐\u{FE0E}", cleNom: "signe_sagittaire", cleElement: "el_feu", cleQualite: "q_double", element: "FEU"),
        Signe(num: 10, symbole: "♑\u{FE0E}", cleNom: "signe_capricorne", cleElement: "el_terre", cleQualite: "q_mobile", element: "TERRE"),
        Signe(num: 11, symbole: "♒\u{FE0E}", cleNom: "signe_verseau", cleElement: "el_air", cleQualite: "q_fixe", element: "AIR"),
        Signe(num: 12, symbole: "♓\u{FE0E}", cleNom: "signe_poissons", cleElement: "el_eau", cleQualite: "q_double", element: "EAU"),
    ]

    /// Colonnes : ♄ ♃ ♂ ☉ ♀ ☿ ☾ ☊ ☋ ⊗ (identique à Android).
    private static let brut = [
        "hubut:21|hadid|bayt|sharaf:19|wabal|farah|lays|bayt||lays",
        "lays|lays|wabal|lays|bayt|hadid|sharaf:3|sharaf:3||sharaf",
        "hadid|wabal|lays|awj|awj|bayt|farah|||quwwa",
        "wabal|sharaf:15|hubut:27|lays|muthallatha|lays|bayt|||quwwa",
        "wabal|muthallatha|awj|bayt|farah|muthallatha|awj|||quwwa",
        "lays|wabal|farah|lays|hubut|sharaf:15|muthallatha|||nahs",
        "sharaf:21|awj|wabal|hubut:19|bayt+farah|muthallatha|lays|||quwwa",
        "lays|lays|bayt|lays|wabal|awj|hubut||bayt|muthallatha",
        "awj|bayt|lays|farah+hadid|hadid|wabal|lays||sharaf:3|muthallatha",
        "bayt|hubut:15|sharaf:27|lays|muthallatha|lays|wabal|||nahs",
        "bayt|farah|hadid|wabal|sharaf|muthallatha|lays|||nahs",
        "farah|bayt|muthallatha|lays|sharaf:27|hubut:15|muthallatha|||sharaf",
    ]

    static let table: [[[Dignite]]] = brut.map { ligne in
        ligne.split(separator: "|", omittingEmptySubsequences: false).map { cell in
            cell.isEmpty ? [] : cell.split(separator: "+").map { part in
                let x = part.split(separator: ":")
                return Dignite(type: TypeDignite(rawValue: String(x[0]))!, degre: x.count > 1 ? Int(x[1]) : nil)
            }
        }
    }

    static func de(_ a: Astre, signe: Int) -> [Dignite] { table[signe - 1][a.rawValue] }

    static let nomsCelestes = ["لوح", "قلم", "عرش", "كرسي"]
    static let nomsCelestesCles = ["celeste_lawh", "celeste_qalam", "celeste_arsh", "celeste_kursi"]
    static let joursLunairesNegatifs: Set<Int> = [3, 5, 13, 16, 21, 26]

    static func jourLunaire(_ date: Date) -> Int {
        Calendar(identifier: .islamicUmmAlQura).component(.day, from: date)
    }
}
