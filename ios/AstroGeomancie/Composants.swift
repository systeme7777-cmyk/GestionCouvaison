import SwiftUI

/// Fond sable avec grain et ondulations de dune.
struct FondSable: View {
    var body: some View {
        ZStack {
            LinearGradient(colors: [C.sableClair, C.sableMoyen, C.sableFonce], startPoint: .top, endPoint: .bottom)
            Canvas { ctx, size in
                for k in 0..<9 {
                    let y0 = size.height * (0.08 + CGFloat(k) * 0.11)
                    var p = Path(); p.move(to: CGPoint(x: 0, y: y0))
                    var x: CGFloat = 0; let pas = size.width / 4
                    while x < size.width {
                        let dy: CGFloat = ((Int(x / pas) + k) % 2 == 0) ? -10 : 10
                        p.addQuadCurve(to: CGPoint(x: x + pas, y: y0), control: CGPoint(x: x + pas / 2, y: y0 + dy))
                        x += pas
                    }
                    ctx.stroke(p, with: .color(C.grain.opacity(0.07)), lineWidth: 1.5)
                }
                var seed: UInt64 = 7
                func rnd() -> CGFloat { seed = seed &* 6364136223846793005 &+ 1442695040888963407; return CGFloat(seed >> 33) / CGFloat(1 << 31) }
                for _ in 0..<700 {
                    let x = rnd() * size.width, y = rnd() * size.height, s = rnd()
                    let r = 0.4 + s * 0.9
                    ctx.fill(Path(ellipseIn: CGRect(x: x - r, y: y - r, width: 2 * r, height: 2 * r)),
                             with: .color((s > 0.5 ? C.grain : .white).opacity(0.1 + Double(s) * 0.18)))
                }
            }
        }
        .ignoresSafeArea()
    }
}

/// Une figure géomantique : 4 lignes de 1 ou 2 points.
struct FigurePoints: View {
    let lignes: Lignes
    var point: CGFloat = 8
    var couleur: Color = C.accent
    var body: some View {
        VStack(spacing: point * 0.72) {
            ForEach(0..<lignes.count, id: \.self) { i in
                HStack(spacing: point * 1.26) {
                    ForEach(0..<lignes[i], id: \.self) { _ in
                        Circle()
                            .fill(RadialGradient(colors: [C.accentClair, couleur], center: .center, startRadius: 0, endRadius: point / 2))
                            .frame(width: point, height: point)
                    }
                }
            }
        }
    }
}

struct Carte<Contenu: View>: View {
    var bordure: Color = C.bordure
    var padding: CGFloat = 16
    @ViewBuilder var contenu: () -> Contenu
    var body: some View {
        VStack(alignment: .leading, spacing: 0) { contenu() }
            .padding(padding)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(LinearGradient(colors: [Color(hex: 0xFFFBF2, alpha: 0.55), Color(hex: 0xFFFBF2, alpha: 0.3)], startPoint: .top, endPoint: .bottom))
            .clipShape(RoundedRectangle(cornerRadius: 20))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(bordure, lineWidth: 1))
    }
}

struct Puce: View {
    let texte: String
    let couleur: Color
    var body: some View {
        Text(texte.uppercased())
            .font(Police.texte(11, .semibold)).kerning(1)
            .foregroundColor(couleur)
            .padding(.horizontal, 10).padding(.vertical, 4)
            .background(Capsule().fill(couleur.opacity(0.14)))
            .overlay(Capsule().stroke(couleur.opacity(0.45), lineWidth: 1))
    }
}

struct TitreSection: View {
    let texte: String
    var body: some View {
        HStack(spacing: 10) {
            Circle().fill(C.accent).frame(width: 6, height: 6)
            Text(texte).font(Police.serif(21, .semibold)).foregroundColor(C.accent)
                .fixedSize(horizontal: false, vertical: true).layoutPriority(1)
            Rectangle().fill(LinearGradient(colors: [C.bordure, .clear], startPoint: .leading, endPoint: .trailing))
                .frame(minWidth: 0, maxWidth: .infinity).frame(height: 1)
        }
        .padding(.top, 22).padding(.bottom, 10)
    }
}

struct Info: View {
    let label: String
    let valeur: String
    var body: some View {
        if !valeur.trimmingCharacters(in: .whitespaces).isEmpty {
            VStack(alignment: .leading, spacing: 2) {
                Text(label.uppercased()).font(Police.texte(11, .medium)).kerning(1.2).foregroundColor(C.texte2)
                Text(valeur).font(Police.texte(16)).foregroundColor(C.texte)
            }
            .padding(.vertical, 6)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

struct BoutonOr: View {
    let texte: String
    var plein = true
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Text(texte).font(Police.texte(15, .bold))
                .foregroundColor(plein ? C.surAccent : C.accent)
                .frame(maxWidth: .infinity).padding(.vertical, 15)
                .background(Group {
                    if plein { LinearGradient(colors: [C.accentClair, C.accent], startPoint: .leading, endPoint: .trailing) }
                    else { Color.clear }
                })
                .clipShape(RoundedRectangle(cornerRadius: 16))
                .overlay(RoundedRectangle(cornerRadius: 16).stroke(C.accent, lineWidth: plein ? 0 : 1.5))
        }
        .buttonStyle(.plain)
    }
}

/// Étiquette de dignité (vert : bon, rouge : mauvais, gris : neutre).
struct PuceDignite: View {
    @EnvironmentObject var L: Langue
    let d: [Dignite]
    var sansDetail = false
    var compacte = false
    var body: some View {
        if !d.isEmpty {
            let ton: Ton = d.contains { $0.type.ton == .favorable } ? .favorable : d[0].type.ton
            let col = C.ton(ton)
            let texte = d.map { x -> String in
                let n = L.t(x.type.cle)
                if sansDetail {
                    return n.components(separatedBy: " (").first!.components(separatedBy: " ☆").first!.trimmingCharacters(in: .whitespaces)
                }
                return n + (x.degre.map { " \($0)°" } ?? "")
            }.joined(separator: " + ")
            Text(texte)
                .font(Police.texte(compacte ? 10 : 12, .semibold))
                .multilineTextAlignment(.center)
                .foregroundColor(col)
                .padding(.horizontal, 6).padding(.vertical, 5)
                .background(RoundedRectangle(cornerRadius: 8).fill(col.opacity(0.12)))
                .overlay(RoundedRectangle(cornerRadius: 8).stroke(col.opacity(0.35), lineWidth: 1))
        }
    }
}

struct SymboleAstre: View {
    let astre: Astre
    var taille: CGFloat = 48
    var body: some View {
        Text(astre.symbole).font(.system(size: taille * 0.5)).foregroundColor(C.accent)
            .frame(width: taille, height: taille)
            .background(Circle().fill(C.accent.opacity(0.14)))
            .overlay(Circle().stroke(C.accent.opacity(0.4), lineWidth: 1))
    }
}

func dateTexte(_ d: Date, _ locale: Locale) -> String {
    let f = DateFormatter(); f.locale = locale; f.dateFormat = "d MMM yyyy · HH:mm"
    return f.string(from: d)
}
