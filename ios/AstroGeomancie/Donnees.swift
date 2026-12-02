import Foundation

struct Figure: Identifiable {
    let num: Int
    let code: String
    let latin, nom, mois, jour, element, elementCode, signe, nomDivin: String
    let pensee, sens, temperament, influence: String
    let sacrifices, arbres, sacrificesMaladies, plantes, metaux: String
    let sacrificesIntro: String
    let sacrificesMaisons: [String]
    let textes: [String]
    var id: Int { num }
    var lignes: Lignes { code.map { Int(String($0))! } }
}

struct Maison: Identifiable {
    let num: Int
    let nom, titre, description, direction, corps: String
    let themes: [String]
    var id: Int { num }
}

/// Données de l'Excel (geomancie.json) + traductions (geomancie_en.json, geomancie_ar.json).
final class Donnees {
    let figures: [Figure]
    let maisons: [Maison]
    func figure(_ n: Int) -> Figure { figures[n - 1] }
    func maison(_ n: Int) -> Maison { maisons[n - 1] }

    private static var cache: [String: Donnees] = [:]
    static func pour(_ langue: String) -> Donnees {
        if let d = cache[langue] { return d }
        let d = Donnees(langue: langue)
        cache[langue] = d
        return d
    }

    private static func json(_ nom: String) -> [String: Any]? {
        guard let url = Bundle.main.url(forResource: nom, withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let obj = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else { return nil }
        return obj
    }

    /// Remplace les champs de base par ceux de la traduction quand ils ne sont pas vides.
    private static func fusion(_ base: inout [String: Any], _ trad: [String: Any]?) {
        guard let trad else { return }
        for (k, v) in trad {
            if let s = v as? String, s.trimmingCharacters(in: .whitespaces).isEmpty { continue }
            if let a = v as? [Any], a.isEmpty { continue }
            base[k] = v
        }
    }

    private init(langue: String) {
        let racine = Donnees.json("geomancie") ?? [:]
        let trad = langue == "fr" ? nil : Donnees.json("geomancie_\(langue)")
        let tf = trad?["figures"] as? [String: Any]
        let tm = trad?["maisons"] as? [String: Any]

        func s(_ o: [String: Any], _ k: String) -> String { (o[k] as? String) ?? "" }
        func l(_ o: [String: Any], _ k: String) -> [String] { (o[k] as? [Any])?.map { ($0 as? String) ?? "" } ?? [] }

        figures = ((racine["figures"] as? [[String: Any]]) ?? []).map { brut in
            var o = brut
            let elementCode = s(brut, "element")
            let num = (brut["num"] as? Int) ?? 0
            Donnees.fusion(&o, tf?["\(num)"] as? [String: Any])
            let sm = l(o, "sacrificesMaisons")
            return Figure(
                num: num, code: s(o, "code"), latin: s(o, "latin"), nom: s(o, "nom"), mois: s(o, "mois"),
                jour: s(o, "jour"), element: s(o, "element"), elementCode: elementCode, signe: s(o, "signe"),
                nomDivin: s(o, "nomDivin"), pensee: s(o, "pensee"), sens: s(o, "sens"),
                temperament: s(o, "temperament"), influence: s(o, "influence"), sacrifices: s(o, "sacrifices"),
                arbres: s(o, "arbres"), sacrificesMaladies: s(o, "sacrificesMaladies"), plantes: s(o, "plantes"),
                metaux: s(o, "metaux"), sacrificesIntro: s(o, "sacrificesIntro"),
                sacrificesMaisons: sm.count == 16 ? sm : Array(repeating: "", count: 16),
                textes: l(o, "textes")
            )
        }
        maisons = ((racine["maisons"] as? [[String: Any]]) ?? []).map { brut in
            var o = brut
            let num = (brut["num"] as? Int) ?? 0
            Donnees.fusion(&o, tm?["\(num)"] as? [String: Any])
            return Maison(num: num, nom: s(o, "nom"), titre: s(o, "titre"), description: s(o, "description"),
                          direction: s(o, "direction"), corps: s(o, "corps"), themes: l(o, "themes"))
        }
    }
}
