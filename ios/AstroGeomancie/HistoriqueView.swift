import SwiftUI

struct HistoriqueView: View {
    @EnvironmentObject var L: Langue
    @EnvironmentObject var historique: Historique
    @EnvironmentObject var routeur: Routeur
    @State private var aSupprimer: Consultation? = nil

    var body: some View {
        VStack(spacing: 0) {
            BarreHaut(titre: L.t("menu_consultations"))
            if historique.items.isEmpty {
                Spacer()
                Text(L.t("historique_vide")).font(Police.texte(16)).foregroundColor(C.texte2).multilineTextAlignment(.center).padding(32)
                Spacer()
            } else {
                ScrollView {
                    VStack(spacing: 10) {
                        ForEach(historique.items) { c in
                            let juge = Geomancie.bouclier(c.meres)[14]
                            Button { routeur.aller(.lecture(c)) } label: {
                                Carte(padding: 14) {
                                    HStack(spacing: 16) {
                                        FigurePoints(lignes: juge, point: 7)
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text(c.client.isEmpty ? L.t("anonyme") : c.client).font(Police.texte(16, .semibold)).foregroundColor(C.texte)
                                            if !c.question.isEmpty {
                                                Text(c.question).font(Police.texte(14)).foregroundColor(C.texte2).lineLimit(2)
                                            }
                                            Text("\(dateTexte(c.date, L.locale)) · \(L.t("juge_court", L.donnees.figure(Geomancie.numero(juge)).latin))")
                                                .font(Police.texte(11, .medium)).foregroundColor(C.accent)
                                        }
                                        Spacer()
                                        Button { aSupprimer = c } label: { Image(systemName: "trash").foregroundColor(C.texte2) }
                                            .buttonStyle(.plain).accessibilityLabel(L.t("supprimer"))
                                    }
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16).padding(.bottom, 32)
                }
            }
        }
        .alert(L.t("supprimer_titre"), isPresented: Binding(get: { aSupprimer != nil }, set: { if !$0 { aSupprimer = nil } })) {
            Button(L.t("supprimer"), role: .destructive) { if let c = aSupprimer { historique.supprimer(c) }; aSupprimer = nil }
            Button(L.t("annuler"), role: .cancel) { aSupprimer = nil }
        } message: {
            Text(L.t("supprimer_texte", (aSupprimer?.client.isEmpty ?? true) ? L.t("ce_consultant") : aSupprimer!.client))
        }
    }
}
