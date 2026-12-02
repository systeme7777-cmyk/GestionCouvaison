import Foundation
import Security

/// Activation par code à usage unique (même serveur Supabase que la version Android).
enum Activation {
    private static let url = URL(string: "https://brjygurugytgfbhioxkw.supabase.co/rest/v1/rpc/astro_activer")!
    /// Clé publique (« publishable ») : elle ne donne accès qu'à la fonction d'activation.
    private static let cle = "sb_publishable_oeLV_qL2oOWBk8ywLyMYzQ_8aqYXHmo"

    enum Resultat { case ok, invalide, dejaUtilise, reseau }

    static var estActive: Bool { UserDefaults.standard.bool(forKey: "active") }

    /// Identifiant du téléphone, gardé dans le trousseau : il survit à une réinstallation.
    static var appareil: String {
        let service = "astro.geomancie.appareil"
        let q: [String: Any] = [kSecClass as String: kSecClassGenericPassword, kSecAttrService as String: service,
                                kSecReturnData as String: true, kSecMatchLimit as String: kSecMatchLimitOne]
        var res: AnyObject?
        if SecItemCopyMatching(q as CFDictionary, &res) == errSecSuccess, let d = res as? Data, let s = String(data: d, encoding: .utf8) {
            return s
        }
        let nouveau = "ios-" + UUID().uuidString
        let add: [String: Any] = [kSecClass as String: kSecClassGenericPassword, kSecAttrService as String: service,
                                  kSecValueData as String: Data(nouveau.utf8),
                                  kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly]
        SecItemAdd(add as CFDictionary, nil)
        return nouveau
    }

    static func activer(_ code: String) async -> Resultat {
        var req = URLRequest(url: url, timeoutInterval: 15)
        req.httpMethod = "POST"
        req.setValue(cle, forHTTPHeaderField: "apikey")
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        req.httpBody = try? JSONSerialization.data(withJSONObject: [
            "p_code": code.trimmingCharacters(in: .whitespacesAndNewlines), "p_appareil": appareil,
        ])
        do {
            let (data, rep) = try await URLSession.shared.data(for: req)
            guard let h = rep as? HTTPURLResponse, (200..<300).contains(h.statusCode) else { return .reseau }
            let txt = String(data: data, encoding: .utf8)?.trimmingCharacters(in: CharacterSet(charactersIn: "\" \n")) ?? ""
            switch txt {
            case "ok":
                UserDefaults.standard.set(true, forKey: "active")
                return .ok
            case "deja_utilise": return .dejaUtilise
            default: return .invalide
            }
        } catch {
            return .reseau
        }
    }
}
