import SwiftUI

struct AstresView: View {
    @EnvironmentObject var L: Langue
    @EnvironmentObject var routeur: Routeur

    var body: some View {
        VStack(spacing: 0) {
            BarreHaut(titre: L.t("menu_astres"))
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    TitreSection(texte: L.t("astres_figures"))
                    ForEach(Astre.allCases) { a in
                        Carte(padding: 14) {
                            HStack(spacing: 12) {
                                SymboleAstre(astre: a, taille: 48)
                                VStack(alignment: .leading) {
                                    Text(L.t(a.cleNom)).font(Police.serif(21)).foregroundColor(C.texte)
                                    Text(a.nomArabe).font(Police.texte(14)).foregroundColor(C.texte2)
                                }
                                Spacer()
                                ForEach(a.figures, id: \.self) { n in
                                    let f = L.donnees.figure(n)
                                    Button { routeur.aller(.figure(n)) } label: {
                                        VStack(spacing: 4) {
                                            FigurePoints(lignes: f.lignes, point: 6, couleur: C.element(f.elementCode))
                                            Text(f.latin).font(Police.texte(11, .medium)).foregroundColor(C.texte).lineLimit(1)
                                        }
                                        .padding(.horizontal, 8).padding(.vertical, 6)
                                        .background(RoundedRectangle(cornerRadius: 12).fill(C.carte))
                                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(C.bordure, lineWidth: 1))
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                        .padding(.vertical, 5)
                    }

                    TitreSection(texte: L.t("table_dignites"))
                    Text(L.t("legende_dignites")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.bottom, 10)
                }
                .padding(.horizontal, 16)

                ScrollView(.horizontal, showsIndicators: false) {
                    VStack(alignment: .leading, spacing: 4) {
                        HStack(spacing: 4) {
                            Text(L.t("colonne_signe")).font(Police.texte(15, .semibold)).foregroundColor(C.accent).frame(width: 116, alignment: .leading)
                            ForEach(Astre.allCases) { a in Text(a.symbole).font(.system(size: 22)).foregroundColor(C.accent).frame(width: 78) }
                            Text("⊗").font(.system(size: 22)).foregroundColor(C.accent).frame(width: 78)
                        }
                        ForEach(Dignites.signes) { s in
                            HStack(spacing: 4) {
                                HStack(spacing: 4) {
                                    Text(s.symbole).font(.system(size: 20)).foregroundColor(C.element(s.element))
                                    VStack(alignment: .leading, spacing: 0) {
                                        Text(L.t(s.cleNom)).font(Police.texte(14, .semibold)).foregroundColor(C.texte).lineLimit(1)
                                        Text(L.t(s.cleElement) + " " + L.t(s.cleQualite)).font(Police.texte(10)).foregroundColor(C.texte2).lineLimit(1)
                                    }
                                }
                                .frame(width: 116, alignment: .leading)
                                ForEach(0..<10, id: \.self) { col in
                                    PuceDignite(d: Dignites.table[s.num - 1][col], compacte: true).frame(width: 78)
                                }
                            }
                            .padding(.vertical, 4)
                            .background(RoundedRectangle(cornerRadius: 10).fill(C.carte))
                        }
                    }
                    .padding(.horizontal, 12)
                }

                VStack(alignment: .leading, spacing: 10) {
                    Text(L.t("colonne_inconnue")).font(Police.texte(14)).foregroundColor(C.texte2)
                    Carte(bordure: C.defavorable.opacity(0.5)) {
                        Text(L.t("jours_lunaires")).font(Police.texte(16, .semibold)).foregroundColor(C.defavorable)
                    }
                }
                .padding(16).padding(.bottom, 30)
            }
        }
    }
}
