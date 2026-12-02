import SwiftUI

struct TirageView: View {
    @EnvironmentObject var L: Langue
    @EnvironmentObject var historique: Historique
    @EnvironmentObject var routeur: Routeur
    @State private var client = ""
    @State private var question = ""
    @State private var meres: [Lignes] = Array(repeating: [1, 1, 1, 1], count: 4)
    @State private var melange = false

    var body: some View {
        VStack(spacing: 0) {
            BarreHaut(titre: L.t("menu_tirage"))
            ScrollView {
                VStack(alignment: .leading, spacing: 10) {
                    champ(L.t("champ_client"), $client)
                    champ(L.t("champ_question"), $question)
                    TitreSection(texte: L.t("meres_titre"))
                    Text(L.t("meres_aide")).font(Police.texte(14)).foregroundColor(C.texte2)
                    // Disposition traditionnelle (4 3 2 1), identique dans toutes les langues
                    HStack(alignment: .top, spacing: 6) {
                        VStack(alignment: .leading, spacing: 0) {
                            Spacer().frame(height: 10 + 42 + 6)
                            ForEach(["ligne_tete", "ligne_cou", "ligne_ventre", "ligne_pieds"], id: \.self) { k in
                                Text(L.t(k)).font(Police.texte(11, .medium)).foregroundColor(C.texte2).frame(height: 46)
                            }
                        }
                        .frame(width: 50, alignment: .leading)
                        ForEach([3, 2, 1, 0], id: \.self) { i in mere(i) }
                    }
                    .environment(\.layoutDirection, .leftToRight)
                    .padding(.top, 4)
                    BoutonOr(texte: L.t("hasard"), plein: false) { melanger() }.padding(.top, 16)
                }
                .padding(.horizontal, 18)
            }
            BoutonOr(texte: L.t("reveler")) {
                guard !melange else { return }
                let c = Consultation(id: Date().timeIntervalSince1970, date: Date(),
                                     client: client.trimmingCharacters(in: .whitespaces),
                                     question: question.trimmingCharacters(in: .whitespaces), meres: meres)
                historique.ajouter(c)
                routeur.chemin.removeLast()
                routeur.aller(.lecture(c))
            }
            .padding(.horizontal, 18).padding(.vertical, 12)
        }
    }

    private func champ(_ label: String, _ v: Binding<String>) -> some View {
        TextField(label, text: v)
            .font(Police.texte(16)).foregroundColor(C.texte)
            .padding(14)
            .overlay(RoundedRectangle(cornerRadius: 16).stroke(C.bordure, lineWidth: 1))
    }

    private func mere(_ i: Int) -> some View {
        VStack(spacing: 0) {
            VStack(spacing: 0) {
                Text("\(i + 1)").font(Police.texte(16, .semibold)).foregroundColor(C.accent)
                Text(L.t("mere")).font(Police.texte(11, .medium)).foregroundColor(C.texte2)
            }
            .frame(height: 42)
            Spacer().frame(height: 6)
            ForEach(0..<4, id: \.self) { l in
                Button {
                    if !melange { meres[i][l] = meres[i][l] == 1 ? 2 : 1 }
                } label: {
                    HStack(spacing: 10) {
                        ForEach(0..<meres[i][l], id: \.self) { _ in Circle().fill(C.accent).frame(width: 13, height: 13) }
                    }
                    .frame(maxWidth: .infinity).frame(height: 46).contentShape(Rectangle())
                }
                .buttonStyle(.plain)
            }
            Text(L.donnees.figure(Geomancie.numero(meres[i])).latin)
                .font(Police.texte(11, .medium)).foregroundColor(C.texte).lineLimit(1).padding(.horizontal, 4).padding(.top, 4)
        }
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity)
        .background(RoundedRectangle(cornerRadius: 18).fill(C.carte))
        .overlay(RoundedRectangle(cornerRadius: 18).stroke(C.bordure, lineWidth: 1))
    }

    private func melanger() {
        guard !melange else { return }
        melange = true
        Task { @MainActor in
            for k in 0..<14 {
                meres = Geomancie.hasard()
                try? await Task.sleep(nanoseconds: UInt64(55 + k * 9) * 1_000_000)
            }
            melange = false
        }
    }
}
