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
    private func fig(_ lec: Lecture, _ h: Int) -> Figure { L.donnees.figure(lec.figures[h - 1]) }

    var body: some View {
        let lec = lecture
        let d = L.donnees
        let resultatSakla = Geomancie.sakla(lec.maisons, choixSakla).map(Geomancie.numero)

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
                    BoutonOr(texte: numeroter ? L.t("numerotation_masquer") : "№  \(L.t("numerotation"))", plein: !numeroter) {
                        withAnimation { numeroter.toggle() }
                    }
                    .padding(.vertical, 12)

                    bouclier(lec, resultatSakla)

                    // Synthèse
                    TitreSection(texte: L.t("synthese"))
                    let hp = lec.probleme
                    carteVerdict(L.t("probleme_titre", hp), "\(d.maison(hp).nom) · \(fig(lec, hp).latin)", fig(lec, hp).textes[hp - 1], C.defavorable) { maisonChoisie = MaisonChoisie(id: hp) }
                    if let dm = lec.damir {
                        carteVerdict(L.t("damir_titre", dm), "\(d.maison(dm).nom) · \(fig(lec, dm).latin)", fig(lec, dm).textes[dm - 1], C.vertBord) { maisonChoisie = MaisonChoisie(id: dm) }
                    } else {
                        Text(L.t("damir_aucun")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.bottom, 10)
                    }
                    let juge = fig(lec, 15)
                    carteVerdict(L.t("juge_maison"), "\(juge.latin) · \(juge.nom)", juge.textes[14], C.element(juge.elementCode)) { routeur.aller(.figure(juge.num)) }
                    let cc = lec.caseClient
                    carteVerdict(L.t("case_label", cc), "\(d.maison(cc).nom) · \(fig(lec, cc).latin)", fig(lec, cc).textes[cc - 1], C.accent) { maisonChoisie = MaisonChoisie(id: cc) }

                    let f1 = fig(lec, 1)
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
                                Text("•  \(d.maison(h).corps)  (\(L.t("maison_n", h)))").font(Police.texte(16)).foregroundColor(C.texte).padding(.top, 4)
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
                            let f = fig(lec, h)
                            Button { maisonChoisie = MaisonChoisie(id: h) } label: {
                                Carte(bordure: k == 1 ? C.accent : C.bordure, padding: 14) {
                                    HStack(spacing: 12) {
                                        Text("\(k)").font(Police.texte(16, .bold)).foregroundColor(C.surAccent).frame(width: 40, height: 40).background(Circle().fill(C.accent))
                                        FigurePoints(lignes: f.lignes, point: 5, couleur: C.element(f.elementCode)).frame(width: 34)
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text("\(L.t("numerotation_ligne", k, h)) · \(d.maison(k).nom)".uppercased()).font(Police.texte(11, .medium)).foregroundColor(C.accent)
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

    private func cellule(_ lec: Lecture, _ h: Int, _ point: CGFloat, _ resultatSakla: Int?) -> some View {
        let num = lec.figures[h - 1]
        let etat = EtatCase(
            probleme: h == lec.probleme,
            damir: h == lec.damir,
            sakla: resultatSakla != nil && num == resultatSakla,
            accent: numeroter ? lec.numerotation[h - 1] == 1 : (h == 15 || h == lec.caseClient),
            numero: numeroter ? lec.numerotation[h - 1] : nil
        )
        return Button { maisonChoisie = MaisonChoisie(id: h) } label: {
            CaseBouclierView(maison: h, figure: L.donnees.figure(num), point: point, etat: etat, apparu: apparu)
        }
        .buttonStyle(.plain)
    }

    private func ligne(_ lec: Lecture, _ maisons: [Int], _ point: CGFloat, _ espace: CGFloat, _ rs: Int?) -> some View {
        HStack(spacing: espace) {
            ForEach(maisons, id: \.self) { h in cellule(lec, h, point, rs) }
        }
    }

    private func bouclier(_ lec: Lecture, _ rs: Int?) -> some View {
        Carte(padding: 10) {
            groupe("groupe_meres_filles")
            ligne(lec, [8, 7, 6, 5, 4, 3, 2, 1], 5, 4, rs)
            groupe("groupe_nieces").padding(.top, 8)
            ligne(lec, [12, 11, 10, 9], 7, 6, rs)
            groupe("groupe_temoins").padding(.top, 8)
            ligne(lec, [14, 13], 8, 8, rs).padding(.horizontal, 50)
            basBouclier(lec, rs)
            legendes(lec)
        }
        .environment(\.layoutDirection, .leftToRight) // disposition traditionnelle, même en arabe
    }

    private func basBouclier(_ lec: Lecture, _ rs: Int?) -> some View {
        HStack(alignment: .top, spacing: 8) {
            VStack(alignment: .leading, spacing: 0) {
                groupe("sentence")
                cellule(lec, 16, 8, rs)
            }
            .frame(maxWidth: .infinity)
            VStack(alignment: .leading, spacing: 0) {
                Text(L.t("le_juge")).font(Police.texte(11, .medium)).foregroundColor(C.accent).padding(.leading, 4).padding(.bottom, 4)
                cellule(lec, 15, 11, rs)
            }
            .frame(maxWidth: .infinity)
        }
        .padding(.top, 8)
    }

    @ViewBuilder
    private func legendes(_ lec: Lecture) -> some View {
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
                            Text("✦ \(L.t("sacrifice")) : \(sac)").font(Police.texte(14)).foregroundColor(C.accent).lineLimit(2)
                        }
                    }
                }
            }
        }
        .buttonStyle(.plain).padding(.vertical, 5)
    }

    // MARK: - Sakla

    private func sakla(_ lec: Lecture, _ resultat: Int?) -> some View {
        SaklaView(lec: lec, resultat: resultat, choix: $choixSakla) { h in maisonChoisie = MaisonChoisie(id: h) }
    }
}

/// Sakla : combinaison libre de maisons.
struct SaklaView: View {
    @EnvironmentObject var L: Langue
    let lec: Lecture
    let resultat: Int?
    @Binding var choix: [Int]
    let onMaison: (Int) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            TitreSection(texte: L.t("sakla_titre"))
            Carte(bordure: C.air.opacity(0.6)) {
                Text(L.t("sakla_aide")).font(Police.texte(14)).foregroundColor(C.texte2)
                grille.padding(.top, 10)
                if let r = resultat {
                    ResultatSaklaView(lec: lec, r: r, choix: choix, onMaison: onMaison)
                    Button { choix.removeAll() } label: {
                        Text(L.t("sakla_effacer")).font(Police.texte(15, .semibold)).foregroundColor(C.accent)
                    }
                    .buttonStyle(.plain).padding(.top, 10)
                } else {
                    Text(L.t("sakla_choisir")).font(Police.texte(14)).foregroundColor(C.texte2).padding(.top, 10)
                }
            }
        }
    }

    private var grille: some View {
        let colonnes: [GridItem] = Array(repeating: GridItem(.fixed(40), spacing: 6), count: 7)
        return LazyVGrid(columns: colonnes, alignment: .leading, spacing: 6) {
            ForEach(1...16, id: \.self) { h in bouton(h) }
        }
    }

    private func bouton(_ h: Int) -> some View {
        let pris: Bool = choix.contains(h)
        let fond: Color = pris ? C.air : C.carte
        let bord: Color = pris ? C.air : C.bordure
        let texte: Color = pris ? C.surAccent : C.texte
        return Button {
            if pris { choix.removeAll { $0 == h } } else { choix.append(h) }
        } label: {
            Text("\(h)").font(Police.texte(15, .bold)).foregroundColor(texte)
                .frame(width: 38, height: 38)
                .background(Circle().fill(fond))
                .overlay(Circle().stroke(bord, lineWidth: 1))
        }
        .buttonStyle(.plain)
    }
}

struct ResultatSaklaView: View {
    @EnvironmentObject var L: Langue
    let lec: Lecture
    let r: Int
    let choix: [Int]
    let onMaison: (Int) -> Void

    var body: some View {
        let f: Figure = L.donnees.figure(r)
        let ou: [Int] = (1...16).filter { lec.figures[$0 - 1] == r }
        let combinaison: String = choix.map { String($0) }.joined(separator: " + ")
        let maisons: String = ou.map { String($0) }.joined(separator: ", ")
        VStack(alignment: .leading, spacing: 0) {
            Text(L.t("sakla_combinaison", combinaison))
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
                        Text(L.t("sakla_presente", maisons)).font(Police.texte(16, .bold)).foregroundColor(C.favorable)
                    }
                }
            }
            .padding(.top, 8)
            ForEach(ou, id: \.self) { h in ligne(f, h) }
        }
    }

    private func ligne(_ f: Figure, _ h: Int) -> some View {
        let texte: String = "› \(L.t("maison_n", h)) · \(L.donnees.maison(h).nom) : \(f.textes[h - 1])"
        return Button { onMaison(h) } label: {
            Text(texte).font(Police.texte(14)).foregroundColor(C.texte).lineLimit(3).multilineTextAlignment(.leading)
        }
        .buttonStyle(.plain).padding(.top, 6)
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
                    ForEach(m.themes, id: \.self) { Text("•  \($0)").font(Police.texte(14)).foregroundColor(C.texte).padding(.bottom, 4) }
                }
                if h >= 13 {
                    Info(label: L.t("nom_celeste"), valeur: "\(Dignites.nomsCelestes[h - 13]) — \(L.t(Dignites.nomsCelestesCles[h - 13]))")
                } else {
                    let s = Dignites.signes[h - 1]
                    Info(label: L.t("colonne_signe"), valeur: "\(s.symbole) \(L.t(s.cleNom))")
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

struct EtatCase {
    let probleme: Bool
    let damir: Bool
    let sakla: Bool
    let accent: Bool
    let numero: Int?
}

/// Une case du bouclier.
struct CaseBouclierView: View {
    let maison: Int
    let figure: Figure
    let point: CGFloat
    let etat: EtatCase
    let apparu: Bool

    private var fond: Color {
        if etat.damir { return C.vertClair.opacity(0.55) }
        if etat.probleme { return C.defavorable.opacity(0.22) }
        if etat.accent { return C.accent.opacity(0.12) }
        return C.carte
    }
    private var bord: Color {
        if etat.probleme { return C.defavorable }
        if etat.sakla { return C.air }
        if etat.damir { return C.vertBord }
        if etat.accent { return C.accent }
        return C.bordure
    }
    private var epais: CGFloat { (etat.probleme || etat.damir || etat.sakla) ? 2 : 1 }

    var body: some View {
        VStack(spacing: 4) {
            entete
            FigurePoints(lignes: figure.lignes, point: point, couleur: C.element(figure.elementCode))
            pied
        }
        .padding(.vertical, 8).padding(.horizontal, 2)
        .frame(maxWidth: .infinity)
        .background(RoundedRectangle(cornerRadius: 12).fill(fond))
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(bord, lineWidth: epais))
        .opacity(apparu ? 1 : 0)
        .scaleEffect(apparu ? 1 : 0.7)
        .animation(.easeOut(duration: 0.45).delay(Double(maison) * 0.08), value: apparu)
    }

    @ViewBuilder private var entete: some View {
        if let n = etat.numero {
            Text("\(n)").font(Police.texte(11, .bold)).foregroundColor(C.surAccent)
                .frame(width: 22, height: 22).background(Circle().fill(C.accent))
        } else {
            Text("\(maison) \(Astre.deFigure(figure.num).symbole)").font(Police.texte(11, .medium)).foregroundColor(C.accent).lineLimit(1)
        }
    }

    @ViewBuilder private var pied: some View {
        if maison <= 12 {
            let s = Dignites.signes[maison - 1]
            Text(s.symbole).font(.system(size: 15)).foregroundColor(C.element(s.element))
        } else {
            Text(Dignites.nomsCelestes[maison - 13]).font(Police.texte(15, .bold)).foregroundColor(C.accent)
        }
    }
}
