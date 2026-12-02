import SwiftUI

struct FiguresView: View {
    @EnvironmentObject var L: Langue
    @EnvironmentObject var routeur: Routeur
    private let colonnes = [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)]

    var body: some View {
        VStack(spacing: 0) {
            BarreHaut(titre: L.t("menu_figures"))
            ScrollView {
                LazyVGrid(columns: colonnes, spacing: 12) {
                    ForEach(L.donnees.figures) { f in
                        let c = C.element(f.elementCode)
                        Button { routeur.aller(.figure(f.num)) } label: {
                            Carte(bordure: c.opacity(0.35)) {
                                HStack {
                                    Text("\(f.num)").font(Police.texte(15, .semibold)).foregroundColor(C.texte2)
                                    Spacer()
                                    Puce(texte: f.element, couleur: c)
                                }
                                FigurePoints(lignes: f.lignes, point: 11, couleur: c)
                                    .frame(maxWidth: .infinity).frame(height: 100)
                                Text(f.latin).font(Police.texte(16, .semibold)).foregroundColor(C.texte).lineLimit(1)
                                Text(f.nom).font(Police.texte(14)).foregroundColor(C.accent)
                            }
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16).padding(.bottom, 32)
            }
        }
    }
}

struct FigureView: View {
    @EnvironmentObject var L: Langue
    let num: Int
    @State private var ouverte: Int? = nil

    var body: some View {
        let f = L.donnees.figure(num)
        let c = C.element(f.elementCode)
        let astre = Astre.deFigure(f.num)
        VStack(spacing: 0) {
            BarreHaut(titre: "\(f.num). \(f.latin)")
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    VStack(spacing: 8) {
                        FigurePoints(lignes: f.lignes, point: 16, couleur: c)
                            .frame(width: 170, height: 170)
                            .background(Circle().fill(c.opacity(0.08)))
                            .overlay(Circle().stroke(c.opacity(0.4), lineWidth: 1))
                        Text(f.latin).font(Police.serif(24, .semibold)).foregroundColor(C.texte).padding(.top, 8)
                        Text(f.nom).font(Police.serif(21, .semibold)).foregroundColor(C.accent)
                        HStack { Puce(texte: f.element, couleur: c); if !f.signe.isEmpty { Puce(texte: f.signe, couleur: C.texte2) } }
                    }
                    .frame(maxWidth: .infinity)

                    TitreSection(texte: L.t("section_signification"))
                    Carte {
                        Text(f.sens).font(Police.texte(16)).foregroundColor(C.texte)
                        if !f.temperament.isEmpty { Text(f.temperament).font(Police.texte(14, .medium)).foregroundColor(C.texte2).padding(.top, 10) }
                        if !f.pensee.isEmpty { Text(L.t("pensees", f.pensee)).font(Police.texte(14)).foregroundColor(C.accentClair).padding(.top, 10) }
                    }

                    TitreSection(texte: L.t("section_correspondances"))
                    Carte {
                        HStack(alignment: .top) { Info(label: L.t("jour"), valeur: f.jour); Info(label: L.t("mois"), valeur: f.mois) }
                        HStack(alignment: .top) { Info(label: L.t("nom_divin"), valeur: f.nomDivin); Info(label: L.t("metal"), valeur: f.metaux) }
                        Info(label: L.t("influence"), valeur: f.influence)
                        Info(label: L.t("plantes"), valeur: f.plantes)
                    }

                    TitreSection(texte: L.t("astre_de_la_figure"))
                    Carte {
                        HStack(spacing: 14) {
                            SymboleAstre(astre: astre, taille: 52)
                            VStack(alignment: .leading) {
                                Text(L.t(astre.cleNom)).font(Police.serif(21)).foregroundColor(C.texte)
                                Text(astre.nomArabe).font(Police.texte(14)).foregroundColor(C.texte2)
                            }
                        }
                    }
                    TitreSection(texte: L.t("dignites_de", L.t(astre.cleNom)))
                    ListeDignitesAstre(astre: astre)

                    TitreSection(texte: L.t("section_pratique"))
                    Carte {
                        Info(label: L.t("sacrifices"), valeur: f.sacrifices)
                        Info(label: L.t("arbres"), valeur: f.arbres)
                        Info(label: L.t("sacrifices_maladies"), valeur: f.sacrificesMaladies)
                    }

                    TitreSection(texte: L.t("sacrifices_selon_maison"))
                    Carte {
                        if !f.sacrificesIntro.isEmpty {
                            Text(f.sacrificesIntro).font(Police.texte(14)).foregroundColor(C.texte2).padding(.bottom, 8)
                        }
                        ForEach(0..<16, id: \.self) { i in
                            if !f.sacrificesMaisons[i].isEmpty {
                                HStack(alignment: .top, spacing: 10) {
                                    Text("\(i + 1)").font(Police.texte(11, .bold)).foregroundColor(C.accent)
                                        .frame(width: 26, height: 26).background(Circle().fill(C.accent.opacity(0.14)))
                                    Text(f.sacrificesMaisons[i]).font(Police.texte(14)).foregroundColor(C.texte)
                                }
                                .padding(.vertical, 5)
                            }
                        }
                    }

                    TitreSection(texte: L.t("section_dans_maisons"))
                    ForEach(0..<16, id: \.self) { i in
                        let m = L.donnees.maison(i + 1)
                        Button { ouverte = ouverte == i ? nil : i } label: {
                            Carte(padding: 14) {
                                HStack {
                                    Text("\(m.num)").font(Police.texte(16, .semibold)).foregroundColor(C.accent).frame(width: 40, alignment: .leading)
                                    Text(m.nom).font(Police.texte(16, .semibold)).foregroundColor(C.texte)
                                    Spacer()
                                    Text(ouverte == i ? "−" : "+").font(Police.texte(21)).foregroundColor(C.accent)
                                }
                                if ouverte == i {
                                    Text(f.textes[i]).font(Police.texte(14)).foregroundColor(C.texte).padding(.top, 8)
                                }
                            }
                        }
                        .buttonStyle(.plain)
                        .padding(.vertical, 5)
                    }
                }
                .padding(.horizontal, 18).padding(.bottom, 40)
            }
        }
    }
}

struct ListeDignitesAstre: View {
    @EnvironmentObject var L: Langue
    let astre: Astre
    var body: some View {
        Carte {
            ForEach(Dignites.signes) { s in
                let d = Dignites.de(astre, signe: s.num)
                HStack {
                    Text(s.symbole).font(.system(size: 18)).foregroundColor(C.element(s.element)).frame(width: 28)
                    Text(L.t(s.cleNom)).font(Police.texte(14)).foregroundColor(C.texte)
                    Spacer()
                    if d.isEmpty { Text("—").foregroundColor(C.texte2) } else { PuceDignite(d: d) }
                }
                .padding(.vertical, 4)
            }
        }
    }
}
