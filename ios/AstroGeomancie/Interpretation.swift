import Foundation

enum Ton { case favorable, defavorable, neutre }

struct Presage: Hashable {
    let titre: String   // clé de traduction
    let texte: String   // clé de traduction
    let ton: Ton
}

struct Lecture {
    let maisons: [Lignes]
    let figures: [Int]          // numéro de figure pour chaque maison (index 0 = maison 1)
    let caseClient: Int
    let quand: String?          // clé de traduction
    let presages: [Presage]
    let sante: [Int]
    let probleme: Int
    let damir: Int?
    let numerotation: [Int]
}

enum Interpretation {
    static func lire(_ meres: [Lignes]) -> Lecture {
        let maisons = Geomancie.bouclier(meres)
        let f = maisons.map(Geomancie.numero)
        func m(_ n: Int) -> Int { f[n - 1] }
        func same(_ h: Int...) -> Bool { h.allSatisfy { m($0) == m(h[0]) } }
        var p: [Presage] = []

        let regleJuge: [String: (String, Ton)] = [
            "1-12": ("p_rien", .defavorable), "2-11": ("p_tout_bien", .favorable),
            "3-10": ("p_trahi", .defavorable), "4-9": ("p_tristesse", .defavorable),
            "7-6": ("p_accident", .defavorable), "8-5": ("p_peur", .defavorable),
            "14-15": ("p_tout_bien", .favorable), "13-16": ("p_rien", .defavorable),
        ]
        if let (t, ton) = regleJuge["\(m(1))-\(m(15))"] { p.append(Presage(titre: "p_titre_juge", texte: t, ton: ton)) }

        if same(1, 8, 16) { p.append(Presage(titre: "p_titre_ni_bana", texte: "p_rien", ton: .defavorable)) }
        if same(2, 10, 16) { p.append(Presage(titre: "p_titre_garcheque", texte: "p_deplacement", ton: .favorable)) }
        else if same(10, 16) { p.append(Presage(titre: "p_titre_massaya", texte: "p_rapide", ton: .favorable)) }
        if same(2, 6, 16) { p.append(Presage(titre: "p_titre_charchique", texte: "p_une_fois", ton: .neutre)) }
        if same(1, 6, 16) { p.append(Presage(titre: "p_titre_ni_dimi", texte: "p_ne_realise_pas", ton: .defavorable)) }
        else if same(6, 16) && !same(2, 6, 16) { p.append(Presage(titre: "p_titre_dimi", texte: "p_rien", ton: .defavorable)) }
        if same(8, 10) { p.append(Presage(titre: "p_titre_massaya_bana", texte: "p_chef_village", ton: .defavorable)) }
        if same(9, 11) { p.append(Presage(titre: "p_titre_9_11", texte: "p_chef_village", ton: .defavorable)) }
        if same(12, 16) { p.append(Presage(titre: "p_titre_demi_colaban", texte: "p_renoncer", ton: .defavorable)) }
        if same(8, 11) { p.append(Presage(titre: "p_titre_8_11", texte: "p_malade", ton: .defavorable)) }

        if m(16) == 15 || m(16) == 11 { p.append(Presage(titre: "p_titre_sentence", texte: "p_aine", ton: .neutre)) }
        if m(9) == 1 { p.append(Presage(titre: "p_titre_9", texte: "p_rdv", ton: .favorable)) }
        if m(1) == 2 { p.append(Presage(titre: "p_titre_1", texte: "p_francs", ton: .neutre)) }
        if m(1) == 5 { p.append(Presage(titre: "p_titre_1", texte: "p_argent", ton: .neutre)) }

        let sante = (2...12).filter { m($0) == m(1) }
        let ou = (2...16).filter { m($0) == m(1) }
        var quand: String? = nil
        if ou.contains(where: { [4, 8, 12, 16].contains($0) }) { quand = "quand_annee" }
        else if ou.contains(where: { [3, 7, 11, 15].contains($0) }) { quand = "quand_mois" }
        else if ou.contains(where: { [2, 6, 10, 14].contains($0) }) { quand = "quand_semaine" }
        else if ou.contains(where: { [5, 9, 13].contains($0) }) { quand = "quand_jours" }

        return Lecture(
            maisons: maisons, figures: f, caseClient: Geomancie.caseClient(maisons), quand: quand,
            presages: p, sante: sante, probleme: Geomancie.probleme(maisons),
            damir: Geomancie.damir(maisons), numerotation: Geomancie.numerotation(f)
        )
    }
}
