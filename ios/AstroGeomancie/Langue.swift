import SwiftUI

/// Langue choisie dans l'application (fr, en, ar) et accès aux textes traduits.
final class Langue: ObservableObject {
    static let disponibles: [(String, String)] = [("fr", "Français"), ("en", "English"), ("ar", "العربية")]

    @Published var code: String {
        didSet { UserDefaults.standard.set(code, forKey: "langue"); bundle = Langue.bundle(code) }
    }
    private var bundle: Bundle

    init() {
        let pref = Locale.preferredLanguages.first.map { String($0.prefix(2)) } ?? "fr"
        let c = UserDefaults.standard.string(forKey: "langue")
            ?? (Langue.disponibles.contains { $0.0 == pref } ? pref : "fr")
        code = c
        bundle = Langue.bundle(c)
    }

    private static func bundle(_ c: String) -> Bundle {
        Bundle.main.path(forResource: c, ofType: "lproj").flatMap(Bundle.init(path:)) ?? .main
    }

    var donnees: Donnees { Donnees.pour(code) }
    var rtl: Bool { code == "ar" }
    var locale: Locale { Locale(identifier: code) }

    func t(_ cle: String) -> String { bundle.localizedString(forKey: cle, value: cle, table: nil) }
    func t(_ cle: String, _ args: CVarArg...) -> String { String(format: t(cle), locale: locale, arguments: args) }
}
