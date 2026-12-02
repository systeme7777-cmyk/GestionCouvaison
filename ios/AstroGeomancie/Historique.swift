import Foundation

struct Consultation: Codable, Identifiable, Hashable {
    let id: Double
    let date: Date
    let client: String
    let question: String
    let meres: [Lignes]
}

/// Historique des consultations, conservé sur le téléphone.
final class Historique: ObservableObject {
    @Published private(set) var items: [Consultation] = []
    private let cle = "historique"

    init() {
        if let data = UserDefaults.standard.data(forKey: cle),
           let l = try? JSONDecoder().decode([Consultation].self, from: data) {
            items = l.sorted { $0.date > $1.date }
        }
    }

    func ajouter(_ c: Consultation) { items = ([c] + items.filter { $0.id != c.id }); sauver() }
    func supprimer(_ c: Consultation) { items.removeAll { $0.id == c.id }; sauver() }
    private func sauver() { UserDefaults.standard.set(try? JSONEncoder().encode(items), forKey: cle) }
}
