import SwiftUI

struct AccueilView: View {
    @EnvironmentObject var L: Langue
    @EnvironmentObject var historique: Historique
    @EnvironmentObject var routeur: Routeur
    @State private var n = 1
    let minuterie = Timer.publish(every: 1.6, on: .main, in: .common).autoconnect()

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                selecteurLangue.padding(.top, 14)
                ZStack {
                    Circle().fill(C.carte).frame(width: 150, height: 150)
                    Circle().stroke(C.bordure, lineWidth: 1).frame(width: 150, height: 150)
                    Circle().stroke(C.bordure, lineWidth: 0.5).frame(width: 128, height: 128)
                    FigurePoints(lignes: Geomancie.lignesDe(n), point: 12)
                        .id(n).transition(.opacity)
                }
                .padding(.top, 18)
                Text(L.t("app_name")).font(Police.serif(30)).kerning(2).foregroundColor(C.accent)
                    .lineLimit(1).minimumScaleFactor(0.6).padding(.top, 26)
                Text(L.t("signature")).font(Police.texte(15, .bold)).kerning(3).foregroundColor(C.texte).padding(.top, 4)
                Text(L.t("accueil_sous_titre")).font(Police.texte(14)).foregroundColor(C.texte2)
                    .multilineTextAlignment(.center).padding(.top, 6)
                VStack(spacing: 14) {
                    carteMenu(L.t("menu_tirage"), L.t("menu_tirage_sous"), "sparkle") { routeur.aller(.tirage) }
                    carteMenu(L.t("menu_consultations"),
                              historique.items.isEmpty ? L.t("consultations_aucune") : L.t("consultations_nb", historique.items.count),
                              "moon") { routeur.aller(.historique) }
                    carteMenu(L.t("menu_figures"), L.t("menu_figures_sous"), "circle.grid.2x2") { routeur.aller(.figures) }
                    carteMenu(L.t("menu_astres"), L.t("menu_astres_sous"), "sun.max") { routeur.aller(.astres) }
                }
                .padding(.top, 36).padding(.bottom, 30)
            }
            .padding(.horizontal, 22)
        }
        .onReceive(minuterie) { _ in withAnimation(.easeInOut(duration: 0.7)) { n = n % 16 + 1 } }
    }

    private var selecteurLangue: some View {
        HStack(spacing: 2) {
            ForEach(Langue.disponibles, id: \.0) { code, nom in
                let actif = code == L.code
                Button { L.code = code } label: {
                    Text(nom).font(Police.texte(15, .semibold))
                        .foregroundColor(actif ? C.surAccent : C.texte2)
                        .padding(.horizontal, 14).padding(.vertical, 7)
                        .background(Capsule().fill(actif ? C.accent : .clear))
                }
                .buttonStyle(.plain)
            }
        }
        .padding(3)
        .overlay(Capsule().stroke(C.bordure, lineWidth: 1))
    }

    private func carteMenu(_ titre: String, _ sous: String, _ icone: String, _ action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Carte(padding: 18) {
                HStack(spacing: 16) {
                    Image(systemName: icone).font(.system(size: 20)).foregroundColor(C.accent)
                        .frame(width: 48, height: 48).background(Circle().fill(C.accent.opacity(0.14)))
                    VStack(alignment: .leading, spacing: 2) {
                        Text(titre).font(Police.serif(21)).foregroundColor(C.texte)
                        Text(sous).font(Police.texte(14)).foregroundColor(C.texte2).multilineTextAlignment(.leading)
                    }
                    Spacer()
                    Image(systemName: "chevron.forward").foregroundColor(C.accent)
                }
            }
        }
        .buttonStyle(.plain)
    }
}
