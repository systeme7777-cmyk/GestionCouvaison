import SwiftUI

struct ActivationView: View {
    @EnvironmentObject var L: Langue
    let onActive: () -> Void
    @State private var code = ""
    @State private var attente = false
    @State private var erreur: String? = nil

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                FigurePoints(lignes: Geomancie.lignesDe(12), point: 12)
                    .frame(width: 130, height: 130).overlay(Circle().stroke(C.bordure, lineWidth: 1))
                    .padding(.top, 48)
                Text(L.t("app_name")).font(Police.serif(30)).kerning(2).foregroundColor(C.accent)
                    .lineLimit(1).minimumScaleFactor(0.6).padding(.top, 22)
                Text(L.t("signature")).font(Police.texte(15, .bold)).kerning(3).foregroundColor(C.texte).padding(.top, 4)
                Carte {
                    Text(L.t("act_titre")).font(Police.serif(21, .semibold)).foregroundColor(C.texte)
                    Text(L.t("act_aide")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.top, 6)
                    TextField(L.t("act_champ"), text: $code)
                        .textInputAutocapitalization(.characters).autocorrectionDisabled()
                        .font(Police.texte(16)).foregroundColor(C.texte)
                        .padding(14)
                        .overlay(RoundedRectangle(cornerRadius: 16).stroke(C.bordure, lineWidth: 1))
                        .padding(.top, 14)
                        .onChange(of: code) { _ in erreur = nil }
                    if let e = erreur {
                        Text(e).font(Police.texte(14, .semibold)).foregroundColor(C.defavorable).padding(.top, 8)
                    }
                    BoutonOr(texte: L.t(attente ? "act_attente" : "act_bouton")) {
                        guard !attente, !code.trimmingCharacters(in: .whitespaces).isEmpty else { return }
                        attente = true
                        Task { @MainActor in
                            let r = await Activation.activer(code.uppercased())
                            attente = false
                            switch r {
                            case .ok: onActive()
                            case .invalide: erreur = L.t("act_invalide")
                            case .dejaUtilise: erreur = L.t("act_deja")
                            case .reseau: erreur = L.t("act_reseau")
                            }
                        }
                    }
                    .padding(.top, 14)
                }
                .padding(.top, 36)
            }
            .padding(.horizontal, 24).padding(.bottom, 30)
        }
    }
}
