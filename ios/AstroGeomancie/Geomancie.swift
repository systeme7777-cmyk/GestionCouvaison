import Foundation

/// Une figure = 4 lignes (tête, cou, ventre, pieds) ; chaque ligne vaut 1 (un point) ou 2 (deux points).
typealias Lignes = [Int]

/// Moteur du tirage géomantique (identique à la version Android).
enum Geomancie {
    static let codes: [String: Int] = [
        "1121": 1, "1222": 2, "2111": 3, "2212": 4,
        "1111": 5, "1212": 6, "2122": 7, "2221": 8,
        "1122": 9, "1221": 10, "2112": 11, "2211": 12,
        "1112": 13, "1211": 14, "2121": 15, "2222": 16,
    ]

    static func code(_ f: Lignes) -> String { f.map(String.init).joined() }
    static func numero(_ f: Lignes) -> Int { codes[code(f)] ?? 1 }
    static func lignesDe(_ numero: Int) -> Lignes {
        let c = codes.first { $0.value == numero }!.key
        return c.map { Int(String($0))! }
    }

    /// Addition géomantique : somme impaire → 1 point, paire → 2 points.
    static func addition(_ a: Lignes, _ b: Lignes) -> Lignes {
        (0..<4).map { a[$0] + b[$0] == 3 ? 1 : 2 }
    }

    /// Les 16 maisons à partir des 4 Mères (index 0 = maison 1).
    static func bouclier(_ m: [Lignes]) -> [Lignes] {
        var h = Array(repeating: [1, 1, 1, 1], count: 16)
        for i in 0..<4 { h[i] = m[i] }
        for l in 0..<4 { h[4 + l] = (0..<4).map { m[$0][l] } }
        h[8] = addition(h[0], h[1])
        h[9] = addition(h[2], h[3])
        h[10] = addition(h[4], h[5])
        h[11] = addition(h[6], h[7])
        h[12] = addition(h[8], h[9])
        h[13] = addition(h[10], h[11])
        h[14] = addition(h[12], h[13])
        h[15] = addition(h[0], h[14])
        return h
    }

    /// « La Case » : total des points des 16 maisons modulo 16 (0 → 16).
    static func caseClient(_ maisons: [Lignes]) -> Int {
        let r = maisons.reduce(0) { $0 + $1.reduce(0, +) } % 16
        return r == 0 ? 16 : r
    }

    /// Maison du problème : points des maisons 1 à 12, divisés par 12 (reste 0 → 12).
    static func probleme(_ maisons: [Lignes]) -> Int {
        let total = maisons.prefix(12).reduce(0) { $0 + $1.reduce(0, +) }
        let r = total % 12
        return r == 0 ? 12 : r
    }

    /// Le Damir : maisons 13 et 14 paires → postes ouverts Air + Eau ÷ 12 ;
    /// impaires → postes ouverts Feu + Terre ÷ 9. nil si parités différentes.
    static func damir(_ maisons: [Lignes]) -> Int? {
        let p13 = maisons[12].reduce(0, +) % 2 == 0
        let p14 = maisons[13].reduce(0, +) % 2 == 0
        guard p13 == p14 else { return nil }
        let lignes = p13 ? [1, 2] : [0, 3]
        let diviseur = p13 ? 12 : 9
        let total = maisons.prefix(15).reduce(0) { acc, f in acc + lignes.filter { f[$0] == 1 }.count }
        let r = total % diviseur
        return r == 0 ? diviseur : r
    }

    /// Numérotation à partir de la maison de la première figure.
    static func numerotation(_ figures: [Int]) -> [Int] {
        let depart = figures[0]
        return (1...16).map { h in ((h - depart + 16) % 16) + 1 }
    }

    /// Sakla : addition des figures des maisons choisies.
    static func sakla(_ maisons: [Lignes], _ choix: [Int]) -> Lignes? {
        guard choix.count >= 2 else { return nil }
        return choix.dropFirst().reduce(maisons[choix[0] - 1]) { addition($0, maisons[$1 - 1]) }
    }

    static func hasard() -> [Lignes] {
        (0..<4).map { _ in (0..<4).map { _ in Int.random(in: 1...2) } }
    }
}
