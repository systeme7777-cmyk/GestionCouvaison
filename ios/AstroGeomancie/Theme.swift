import SwiftUI

extension Color {
    init(hex: UInt32, alpha: Double = 1) {
        self.init(.sRGB, red: Double((hex >> 16) & 0xFF) / 255, green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255, opacity: alpha)
    }
}

/// Palette « sable du désert » (identique à Android).
enum C {
    static let sableClair = Color(hex: 0xF4E6C8)
    static let sableMoyen = Color(hex: 0xE6CB98)
    static let sableFonce = Color(hex: 0xD2AE72)
    static let grain = Color(hex: 0x8A6238)
    static let surface = Color(hex: 0xF8EEDA)
    static let accent = Color(hex: 0x9C4F1E)
    static let accentClair = Color(hex: 0xC98A45)
    static let surAccent = Color(hex: 0xFFF7E8)
    static let texte = Color(hex: 0x3A2614)
    static let texte2 = Color(hex: 0x7A5C3A)
    static let carte = Color.white.opacity(0.4)
    static let bordure = Color(hex: 0x7A5230, alpha: 0.33)
    static let feu = Color(hex: 0xC0441C)
    static let air = Color(hex: 0x2E6C9A)
    static let eau = Color(hex: 0x17786E)
    static let terre = Color(hex: 0x6E4A22)
    static let favorable = Color(hex: 0x2E7D4F)
    static let defavorable = Color(hex: 0xB3261E)
    static let vertClair = Color(hex: 0x7CD67F)
    static let vertBord = Color(hex: 0x3E9E45)

    static func element(_ e: String) -> Color {
        switch e.uppercased().trimmingCharacters(in: .whitespaces) {
        case "FEU": return feu
        case "AIR": return air
        case "EAU": return eau
        case "TERRE": return terre
        default: return accent
        }
    }

    static func ton(_ t: Ton) -> Color {
        switch t { case .favorable: return favorable; case .defavorable: return defavorable; case .neutre: return texte2 }
    }
}

enum Police {
    static func serif(_ taille: CGFloat, _ poids: Font.Weight = .bold) -> Font { .system(size: taille, weight: poids, design: .serif) }
    static func texte(_ taille: CGFloat, _ poids: Font.Weight = .regular) -> Font { .system(size: taille, weight: poids) }
}
