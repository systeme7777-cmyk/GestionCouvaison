import SwiftUI

enum Route: Hashable {
    case tirage, figures, historique, astres
    case figure(Int)
    case lecture(Consultation)
}

final class Routeur: ObservableObject {
    @Published var chemin: [Route] = []
    func aller(_ r: Route) { chemin.append(r) }
    func retour() { if !chemin.isEmpty { chemin.removeLast() } }
}

@main
struct AstroGeomancieApp: App {
    @StateObject private var langue = Langue()
    @StateObject private var historique = Historique()
    @StateObject private var routeur = Routeur()
    @State private var active = Activation.estActive

    var body: some Scene {
        WindowGroup {
            ZStack {
                FondSable()
                if !active {
                    ActivationView { active = true }
                } else {
                    NavigationStack(path: $routeur.chemin) {
                        AccueilView()
                            .navigationDestination(for: Route.self) { r in
                                Group {
                                    switch r {
                                    case .tirage: TirageView()
                                    case .figures: FiguresView()
                                    case .historique: HistoriqueView()
                                    case .astres: AstresView()
                                    case .figure(let n): FigureView(num: n)
                                    case .lecture(let c): LectureView(consultation: c)
                                    }
                                }
                                .background(FondSable())
                                .toolbar(.hidden, for: .navigationBar)
                            }
                            .toolbar(.hidden, for: .navigationBar)
                    }
                }
            }
            .environmentObject(langue)
            .environmentObject(historique)
            .environmentObject(routeur)
            .environment(\.layoutDirection, langue.rtl ? .rightToLeft : .leftToRight)
            .environment(\.locale, langue.locale)
            .preferredColorScheme(.light)
            .tint(C.accent)
        }
    }
}

/// Barre du haut avec bouton retour.
struct BarreHaut: View {
    @EnvironmentObject var routeur: Routeur
    @EnvironmentObject var L: Langue
    let titre: String
    var body: some View {
        HStack(spacing: 8) {
            Button { routeur.retour() } label: {
                Image(systemName: "chevron.backward").font(.system(size: 20, weight: .semibold)).foregroundColor(C.accent)
                    .frame(width: 44, height: 44)
            }
            .accessibilityLabel(L.t("retour"))
            Text(titre).font(Police.serif(21, .semibold)).foregroundColor(C.texte).lineLimit(1)
            Spacer()
        }
        .padding(.horizontal, 4)
    }
}
