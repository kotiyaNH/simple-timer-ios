import SwiftUI

private enum Key: Hashable {
    case digit(Int), decimal, op(Operation), equals, clear, sign, percent

    var title: String {
        switch self {
        case .digit(let d): return "\(d)"
        case .decimal: return "."
        case .op(let o): return o.rawValue
        case .equals: return "="
        case .clear: return "AC"
        case .sign: return "±"
        case .percent: return "%"
        }
    }

    var accessibilityName: String {
        switch self {
        case .digit(let d): return "\(d)"
        case .decimal: return "小数点"
        case .op(.add): return "加"
        case .op(.subtract): return "减"
        case .op(.multiply): return "乘"
        case .op(.divide): return "除"
        case .equals: return "等于"
        case .clear: return "清除"
        case .sign: return "正负号"
        case .percent: return "百分比"
        }
    }
}

struct ContentView: View {
    @State private var engine = CalculatorEngine()

    private let rows: [[Key]] = [
        [.clear, .sign, .percent, .op(.divide)],
        [.digit(7), .digit(8), .digit(9), .op(.multiply)],
        [.digit(4), .digit(5), .digit(6), .op(.subtract)],
        [.digit(1), .digit(2), .digit(3), .op(.add)],
        [.digit(0), .decimal, .equals],
    ]

    private let spacing: CGFloat = 12

    var body: some View {
        GeometryReader { geo in
            let side = (geo.size.width - spacing * 5) / 4
            VStack(spacing: spacing) {
                Spacer(minLength: 0)
                Text(engine.display)
                    .font(.system(size: 88, weight: .light))
                    .minimumScaleFactor(0.4)
                    .lineLimit(1)
                    .frame(maxWidth: .infinity, alignment: .trailing)
                    .padding(.horizontal, spacing * 2)
                    .foregroundStyle(.white)
                    .accessibilityLabel("显示 \(engine.display)")

                ForEach(rows.indices, id: \.self) { r in
                    HStack(spacing: spacing) {
                        ForEach(rows[r], id: \.self) { key in
                            button(for: key, side: side)
                        }
                    }
                }
            }
            .padding(.bottom, spacing)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .background(Color.black.ignoresSafeArea())
    }

    @ViewBuilder
    private func button(for key: Key, side: CGFloat) -> some View {
        let wide = key == .digit(0)
        let title = key == .clear ? engine.clearTitle : key.title
        let selected: Bool = {
            if case .op(let o) = key { return engine.pendingOperation == o }
            return false
        }()

        Button {
            handle(key)
        } label: {
            Text(title)
                .font(.system(size: 34, weight: .regular))
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .frame(width: wide ? side * 2 + spacing : side, height: side)
                .foregroundStyle(foreground(key, selected: selected))
                .background(background(key, selected: selected), in: Capsule())
                .contentShape(Capsule())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(key.accessibilityName)
    }

    private func handle(_ key: Key) {
        switch key {
        case .digit(let d): engine.inputDigit(d)
        case .decimal: engine.inputDecimal()
        case .op(let o): engine.inputOperation(o)
        case .equals: engine.equals()
        case .clear: engine.clear()
        case .sign: engine.toggleSign()
        case .percent: engine.percent()
        }
    }

    private func background(_ key: Key, selected: Bool) -> Color {
        switch key {
        case .op, .equals: return selected ? .white : .orange
        case .clear, .sign, .percent: return Color(white: 0.65)
        default: return Color(white: 0.2)
        }
    }

    private func foreground(_ key: Key, selected: Bool) -> Color {
        switch key {
        case .op: return selected ? .orange : .white
        case .clear, .sign, .percent: return .black
        default: return .white
        }
    }
}

#Preview {
    ContentView()
}
