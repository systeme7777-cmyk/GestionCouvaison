import SwiftUI

struct MaisonChoisie: Identifiable { let id: Int }

struct LectureView: View {
    @EnvironmentObject var L: Langue
    @EnvironmentObject var routeur: Routeur
    let consultation: Consultation
    @State private var numeroter = false
    @State private var choixSakla: [Int] = []
    @State private var maisonChoisie: MaisonChoisie? = nil
    @State private var apparu = false

    private var lecture: Lecture { Interpretation.lire(consultation.meres) }

    var body: some View {
        let lec = lecture
        let d = L.donnees
        let resultatSakla = Geomancie.sakla(lec.maisons, choixSakla).map(Geomancie.numero)
        func fig(_ h: Int) -> Figure { d.figure(lec.figures[h - 1]) }

        VStack(spacing: 0) {
            BarreHaut(titre: L.t("lecture_titre"))
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    // En-tête
                    Text(consultation.client.isEmpty ? L.t("anonyme") : consultation.client).font(Police.serif(24, .semibold)).foregroundColor(C.texte)
                    if !consultation.question.isEmpty {
                        Text("« \(consultation.question) »").font(Police.texte(16)).foregroundColor(C.accentClair)
                    }
                    Text(dateTexte(consultation.date, L.locale)).font(Police.texte(11, .medium)).foregroundColor(C.texte2)
                    BoutonOr(texte: numeroter ? L.t("numerotation_masquer") : "№  " + L.t("numerotation"), plein: !numeroter) {
                        withAnimation { numeroter.toggle() }
                    }
                    .padding(.vertical, 12)

                    bouclier(lec, resultatSakla)

                    // Synthèse
                    TitreSection(texte: L.t("synthese"))
                    let hp = lec.probleme
                    carteVerdict(L.t("probleme_titre", hp), "\(d.maison(hp).nom) · \(fig(hp).latin)", fig(hp).textes[hp - 1], C.defavorable) { maisonChoisie = MaisonChoisie(id: hp) }
                    if let dm = lec.damir {
                        carteVerdict(L.t("damir_titre", dm), "\(d.maison(dm).nom) · \(fig(dm).latin)", fig(dm).textes[dm - 1], C.vertBord) { maisonChoisie = MaisonChoisie(id: dm) }
                    } else {
                        Text(L.t("damir_aucun")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.bottom, 10)
                    }
                    let juge = fig(15)
                    carteVerdict(L.t("juge_maison"), juge.latin + " · " + juge.nom, juge.textes[14], C.element(juge.elementCode)) { routeur.aller(.figure(juge.num)) }
                    let cc = lec.caseClient
                    carteVerdict(L.t("case_label", cc), "\(d.maison(cc).nom) · \(fig(cc).latin)", fig(cc).textes[cc - 1], C.accent) { maisonChoisie = MaisonChoisie(id: cc) }

                    let f1 = fig(1)
                    let jl = Dignites.jourLunaire(consultation.date)
                    let neg = Dignites.joursLunairesNegatifs.contains(jl)
                    Carte {
                        Text(L.t("quand").uppercased()).font(Police.texte(11, .medium)).kerning(1.2).foregroundColor(C.texte2)
                        Text(lec.quand.map { L.t($0) } ?? L.t("quand_aucun")).font(Police.texte(16, .semibold)).foregroundColor(C.texte).padding(.top, 4)
                        Text(L.t(neg ? "jour_lunaire_negatif" : "jour_lunaire", jl)).font(Police.texte(14, neg ? .bold : .regular))
                            .foregroundColor(neg ? C.defavorable : C.texte2)
                        Text(L.t("jour_favorable", f1.jour, f1.mois)).font(Police.texte(14)).foregroundColor(C.accentClair)
                        if !f1.pensee.isEmpty {
                            Text(L.t("pensees_consultant").uppercased()).font(Police.texte(11, .medium)).kerning(1.2).foregroundColor(C.texte2).padding(.top, 10)
                            Text(f1.pensee).font(Police.texte(16)).foregroundColor(C.texte)
                        }
                    }

                    if !lec.presages.isEmpty {
                        TitreSection(texte: L.t("presages"))
                        ForEach(lec.presages, id: \.self) { p in
                            let col = C.ton(p.ton)
                            Carte(bordure: col.opacity(0.5), padding: 14) {
                                HStack(alignment: .top, spacing: 12) {
                                    Circle().fill(col).frame(width: 8, height: 8).padding(.top, 6)
                                    VStack(alignment: .leading) {
                                        Text(L.t(p.titre).uppercased()).font(Police.texte(11, .medium)).foregroundColor(col)
                                        Text(L.t(p.texte)).font(Police.texte(16)).foregroundColor(C.texte)
                                    }
                                }
                            }
                            .padding(.bottom, 8)
                        }
                    }

                    if !lec.sante.isEmpty {
                        TitreSection(texte: L.t("sante"))
                        Carte {
                            Text(L.t("sante_intro", f1.latin)).font(Police.texte(14)).foregroundColor(C.texte2)
                            ForEach(lec.sante, id: \.self) { h in
                                Text("•  " + d.maison(h).corps + "  (" + L.t("maison_n", h) + ")").font(Police.texte(16)).foregroundColor(C.texte).padding(.top, 4)
                            }
                        }
                    }

                    Text(L.t("note_puissantes")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.top, 14)

                    sakla(lec, resultatSakla)

                    if numeroter {
                        TitreSection(texte: L.t("numerotation"))
                        Text(L.t("numerotation_intro", f1.latin, f1.num)).font(Police.texte(14)).foregroundColor(C.texte2).padding(.bottom, 8)
                        ForEach(1...16, id: \.self) { k in
                            let h = (lec.numerotation.firstIndex(of: k) ?? 0) + 1
                            let f = fig(h)
                            Button { maisonChoisie = MaisonChoisie(id: h) } label: {
                                Carte(bordure: k == 1 ? C.accent : C.bordure, padding: 14) {
                                    HStack(spacing: 12) {
                                        Text("\(k)").font(Police.texte(16, .bold)).foregroundColor(C.surAccent).frame(width: 40, height: 40).background(Circle().fill(C.accent))
                                        FigurePoints(lignes: f.lignes, point: 5, couleur: C.element(f.elementCode)).frame(width: 34)
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text((L.t("numerotation_ligne", k, h) + " · " + d.maison(k).nom).uppercased()).font(Police.texte(11, .medium)).foregroundColor(C.accent)
                                            Text("\(f.latin) — \(f.nom)").font(Police.texte(16, .semibold)).foregroundColor(C.texte)
                                            Text(f.textes[k - 1]).font(Police.texte(14)).foregroundColor(C.texte2).lineLimit(3)
                                        }
                                    }
                                }
                            }
                            .buttonStyle(.plain).padding(.vertical, 5)
                        }
                    }

                    TitreSection(texte: L.t("les_16_maisons"))
                    ForEach(1...16, id: \.self) { h in carteMaison(lec, h) }
                }
                .padding(.horizontal, 16).padding(.bottom, 40)
            }
        }
        .sheet(item: $maisonChoisie) { m in
            DetailMaisonView(h: m.id, numFigure: lec.figures[m.id - 1]) { n in
                maisonChoisie = nil
                routeur.aller(.figure(n))
            }
            .environmentObject(L)
            .environment(\.layoutDirection, L.rtl ? .rightToLeft : .leftToRight)
            .presentationDetents([.large])
        }
        .onAppear { withAnimation(.easeOut(duration: 1.2)) { apparu = true } }
    }

    // MARK: - Bouclier

    private func bouclier(_ lec: Lecture, _ resultatSakla: Int?) -> some View {
        func cellule(_ h: Int, point: CGFloat) -> some View {
            let f = L.donnees.figure(lec.figures[h - 1])
            let astre = Astre.deFigure(f.num)
            let probleme = h == lec.probleme
            let damir = h == lec.damir
            let sakla = resultatSakla != nil && lec.figures[h - 1] == resultatSakla
            let accent = numeroter ? lec.numerotation[h - 1] == 1 : (h == 15 || h == lec.caseClient)
            let fond: Color = damir ? C.vertClair.opacity(0.55) : probleme ? C.defavorable.opacity(0.22) : accent ? C.accent.opacity(0.12) : C.carte
            let bord: Color = probleme ? C.defavorable : sakla ? C.air : damir ? C.vertBord : accent ? C.accent : C.bordure
            return Button { maisonChoisie = MaisonChoisie(id: h) } label: {
                VStack(spacing: 4) {
                    if numeroter {
                        Text("\(lec.numerotation[h - 1])").font(Police.texte(11, .bold)).foregroundColor(C.surAccent)
                            .frame(width: 22, height: 22).background(Circle().fill(C.accent))
                    } else {
                        Text("\(h) \(astre.symbole)").font(Police.texte(11, .medium)).foregroundColor(C.accent).lineLimit(1)
                    }
                    FigurePoints(lignes: f.lignes, point: point, couleur: C.element(f.elementCode))
                    if h <= 12 {
                        let s = Dignites.signes[h - 1]
                        Text(s.symbole).font(.system(size: 15)).foregroundColor(C.element(s.element))
                    } else {
                        Text(Dignites.nomsCelestes[h - 13]).font(Police.texte(15, .bold)).foregroundColor(C.accent)
                    }
                }
                .padding(.vertical, 8).padding(.horizontal, 2)
                .frame(maxWidth: .infinity)
                .background(RoundedRectangle(cornerRadius: 12).fill(fond))
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(bord, lineWidth: (probleme || damir || sakla) ? 2 : 1))
                .opacity(apparu ? 1 : 0)
                .scaleEffect(apparu ? 1 : 0.7)
                .animation(.easeOut(duration: 0.45).delay(Double(h) * 0.08), value: apparu)
            }
            .buttonStyle(.plain)
        }
        return Carte(padding: 10) {
            groupe("groupe_meres_filles")
            HStack(spacing: 4) { ForEach(Array((1...8).reversed()), id: \.self) { cellule($0, point: 5) } }
            groupe("groupe_nieces").padding(.top, 8)
            HStack(spacing: 6) { ForEach(Array((9...12).reversed()), id: \.self) { cellule($0, point: 7) } }
            groupe("groupe_temoins").padding(.top, 8)
            HStack(spacing: 8) {
                Spacer().frame(maxWidth: .infinity)
                cellule(14, point: 8).frame(maxWidth: .infinity).layoutPriority(1)
                cellule(13, point: 8).frame(maxWidth: .infinity).layoutPriority(1)
                Spacer().frame(maxWidth: .infinity)
            }
            HStack(alignment: .top, spacing: 8) {
                VStack(alignment: .leading) { groupe("sentence"); cellule(16, point: 8) }
                VStack(alignment: .leading) { Text(L.t("le_juge")).font(Police.texte(11, .medium)).foregroundColor(C.accent).padding(.leading, 4); cellule(15, point: 11) }
                    .frame(maxWidth: .infinity).layoutPriority(1.4)
            }
            .padding(.top, 8)
            HStack(spacing: 6) {
                Circle().fill(C.defavorable).frame(width: 10, height: 10)
                Text(L.t("probleme_legende")).font(Police.texte(11, .medium)).foregroundColor(C.defavorable)
            }
            .frame(maxWidth: .infinity).padding(.top, 8)
            if lec.damir != nil {
                HStack(spacing: 6) {
                    Circle().fill(C.vertClair).frame(width: 10, height: 10).overlay(Circle().stroke(C.vertBord))
                    Text(L.t("damir_legende")).font(Police.texte(11, .medium)).foregroundColor(C.vertBord)
                }
                .frame(maxWidth: .infinity)
            }
            Text(L.t("toucher_maison")).font(Police.texte(11, .medium)).foregroundColor(C.texte2).frame(maxWidth: .infinity).padding(.top, 4)
        }
        .environment(\.layoutDirection, .leftToRight) // disposition traditionnelle, même en arabe
    }

    private func groupe(_ cle: String) -> some View {
        Text(L.t(cle)).font(Police.texte(11, .medium)).foregroundColor(C.texte2).padding(.leading, 4).padding(.bottom, 4)
    }

    // MARK: - Cartes

    private func carteVerdict(_ label: String, _ titre: String, _ texte: String, _ couleur: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Carte(bordure: couleur.opacity(0.6)) {
                Text(label.uppercased()).font(Police.texte(11, .medium)).kerning(1.2).foregroundColor(couleur)
                Text(titre).font(Police.serif(21, .semibold)).foregroundColor(C.texte).padding(.top, 4)
                Text(texte).font(Police.texte(16)).foregroundColor(C.texte.opacity(0.9)).padding(.top, 6).multilineTextAlignment(.leading)
            }
        }
        .buttonStyle(.plain).padding(.bottom, 10)
    }

    private func carteMaison(_ lec: Lecture, _ h: Int) -> some View {
        let m = L.donnees.maison(h)
        let f = L.donnees.figure(lec.figures[h - 1])
        let astre = Astre.deFigure(f.num)
        let bord: Color = h == lec.probleme ? C.defavorable : h == lec.damir ? C.vertBord : C.bordure
        return Button { maisonChoisie = MaisonChoisie(id: h) } label: {
            Carte(bordure: bord, padding: 14) {
                HStack(alignment: .center, spacing: 12) {
                    FigurePoints(lignes: f.lignes, point: 6, couleur: C.element(f.elementCode)).frame(width: 52)
                    VStack(alignment: .leading, spacing: 3) {
                        Text("\(m.num) · \(m.nom) · \(astre.symbole) \(L.t(astre.cleNom))".uppercased()).font(Police.texte(11, .medium)).foregroundColor(C.accent)
                        Text("\(f.latin) — \(f.nom)").font(Police.texte(16, .semibold)).foregroundColor(C.texte)
                        if h <= 12 { PuceDignite(d: Dignites.de(astre, signe: h), sansDetail: true) }
                        Text(f.textes[h - 1]).font(Police.texte(14)).foregroundColor(C.texte2).lineLimit(2).multilineTextAlignment(.leading)
                        let sac = f.sacrificesMaisons[h - 1]
                        if !sac.isEmpty {
                            Text("✦ " + L.t("sacrifice") + " : " + sac).font(Police.texte(14)).foregroundColor(C.accent).lineLimit(2)
                        }
                    }
                }
            }
        }
        .buttonStyle(.plain).padding(.vertical, 5)
    }

    // MARK: - Sakla

    private func sakla(_ lec: Lecture, _ resultat: Int?) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            TitreSection(texte: L.t("sakla_titre"))
            Carte(bordure: C.air.opacity(0.6)) {
                Text(L.t("sakla_aide")).font(Police.texte(14)).foregroundColor(C.texte2)
                LazyVGrid(columns: Array(repeating: GridItem(.fixed(40), spacing: 6), count: 7), alignment: .leading, spacing: 6) {
                    ForEach(1...16, id: \.self) { h in
                        let pris = choixSakla.contains(h)
                        Button {
                            if pris { choixSakla.removeAll { $0 == h } } else { choixSakla.append(h) }
                        } label: {
                            Text("\(h)").font(Police.texte(15, .bold)).foregroundColor(pris ? C.surAccent : C.texte)
                                .frame(width: 38, height: 38)
                                .background(Circle().fill(pris ? C.air : C.carte))
                                .overlay(Circle().stroke(pris ? C.air : C.bordure, lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.top, 10)
                if let r = resultat {
                    let f = L.donnees.figure(r)
                    let ou = (1...16).filter { lec.figures[$0 - 1] == r }
                    Text(L.t("sakla_combinaison", choixSakla.map(String.init).joined(separator: " + ")))
                        .font(Police.texte(15, .semibold)).foregroundColor(C.air).padding(.top, 10)
                    HStack(spacing: 14) {
                        FigurePoints(lignes: f.lignes, point: 8, couleur: C.element(f.elementCode))
                            .frame(width: 72, height: 72)
                            .background(RoundedRectangle(cornerRadius: 16).fill(C.air.opacity(0.12)))
                        VStack(alignment: .leading, spacing: 4) {
                            Text("\(f.latin) — \(f.nom)").font(Police.texte(16, .semibold)).foregroundColor(C.texte)
                            if ou.isEmpty {
                                Text(L.t("sakla_absente")).font(Police.texte(16, .bold)).foregroundColor(C.defavorable)
                            } else {
                                Text(L.t("sakla_presente", ou.map(String.init).joined(separator: ", "))).font(Police.texte(16, .bold)).foregroundColor(C.favorable)
                            }
                        }
                    }
                    .padding(.top, 8)
                    ForEach(ou, id: \.self) { h in
                        Button { maisonChoisie = MaisonChoisie(id: h) } label: {
                            Text("› " + L.t("maison_n", h) + " · " + L.donnees.maison(h).nom + " : " + f.textes[h - 1])
                                .font(Police.texte(14)).foregroundColor(C.texte).lineLimit(3).multilineTextAlignment(.leading)
                        }
                        .buttonStyle(.plain).padding(.top, 6)
                    }
                    Button { choixSakla.removeAll() } label: {
                        Text(L.t("sakla_effacer")).font(Police.texte(15, .semibold)).foregroundColor(C.accent)
                    }
                    .buttonStyle(.plain).padding(.top, 10)
                } else {
                    Text(L.t("sakla_choisir")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.top, 10)
                }
            }
        }
    }
}

/// Fiche d'une maison (ouverte en touchant une case du bouclier).
struct DetailMaisonView: View {
    @EnvironmentObject var L: Langue
    let h: Int
    let numFigure: Int
    let onFigure: (Int) -> Void

    var body: some View {
        let m = L.donnees.maison(h)
        let f = L.donnees.figure(numFigure)
        let col = C.element(f.elementCode)
        let astre = Astre.deFigure(f.num)
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(L.t("maison_n", m.num).uppercased()).font(Police.texte(11, .medium)).foregroundColor(C.accent)
                        Text(m.nom).font(Police.serif(24, .semibold)).foregroundColor(C.texte)
                        Text(m.titre).font(Police.texte(14)).foregroundColor(C.texte2)
                    }
                    Spacer()
                    FigurePoints(lignes: f.lignes, point: 9, couleur: col)
                        .frame(width: 84, height: 84).background(Circle().fill(col.opacity(0.1)))
                        .overlay(Circle().stroke(col.opacity(0.5)))
                }
                Button { onFigure(f.num) } label: {
                    Carte(bordure: col.opacity(0.5)) {
                        HStack {
                            Text("\(f.latin) — \(f.nom)").font(Police.texte(16, .semibold)).foregroundColor(C.texte)
                            Spacer()
                            Puce(texte: f.element, couleur: col)
                        }
                        if h <= 12 { PuceDignite(d: Dignites.de(astre, signe: h), sansDetail: true).padding(.top, 6) }
                        Text(f.textes[h - 1]).font(Police.texte(16)).foregroundColor(C.texte).padding(.top, 8).multilineTextAlignment(.leading)
                        Text(L.t("voir_fiche")).font(Police.texte(15, .semibold)).foregroundColor(C.accent).padding(.top, 8)
                    }
                }
                .buttonStyle(.plain).padding(.top, 16)

                TitreSection(texte: L.t("sacrifice"))
                Carte(bordure: C.accent.opacity(0.5)) {
                    let sac = f.sacrificesMaisons[h - 1]
                    Text(sac.isEmpty ? L.t("sacrifice_aucun") : sac).font(Police.texte(16)).foregroundColor(sac.isEmpty ? C.texte2 : C.texte)
                    if !f.sacrificesIntro.isEmpty {
                        Text(f.sacrificesIntro).font(Police.texte(14)).foregroundColor(C.texte2).padding(.top, 8)
                    }
                }

                if !m.themes.isEmpty {
                    TitreSection(texte: L.t("domaines"))
                    ForEach(m.themes, id: \.self) { Text("•  " + $0).font(Police.texte(14)).foregroundColor(C.texte).padding(.bottom, 4) }
                }
                if h >= 13 {
                    Info(label: L.t("nom_celeste"), valeur: Dignites.nomsCelestes[h - 13] + " — " + L.t(Dignites.nomsCelestesCles[h - 13]))
                } else {
                    let s = Dignites.signes[h - 1]
                    Info(label: L.t("colonne_signe"), valeur: s.symbole + " " + L.t(s.cleNom))
                }
                HStack(alignment: .top) {
                    Info(label: L.t("direction"), valeur: m.direction)
                    Info(label: L.t("partie_corps"), valeur: m.corps)
                }
                Info(label: L.t("description"), valeur: m.description)
            }
            .padding(20)
        }
        .background(C.surface.ignoresSafeArea())
    }
}
