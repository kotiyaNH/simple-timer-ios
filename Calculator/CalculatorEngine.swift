import Foundation

enum Operation: String {
    case add = "+", subtract = "−", multiply = "×", divide = "÷"

    func apply(_ a: Double, _ b: Double) -> Double? {
        switch self {
        case .add: return a + b
        case .subtract: return a - b
        case .multiply: return a * b
        case .divide: return b == 0 ? nil : a / b
        }
    }
}

/// 纯逻辑计算器引擎（不依赖 UI，便于单元测试）
struct CalculatorEngine {
    private(set) var display: String = "0"
    private(set) var pendingOperation: Operation?
    private var accumulator: Double?
    private var isTyping = false      // 正在输入新数字
    private var lastOperand: Double?  // 用于连续按 "="
    private var lastOperation: Operation?
    private var hasError = false

    private static let maxDigits = 9

    /// AC / C 按钮标题
    var clearTitle: String { (isTyping && display != "0") ? "C" : "AC" }

    // MARK: - 输入

    mutating func inputDigit(_ digit: Int) {
        if hasError { allClear() }
        if isTyping {
            guard digitCount(display) < Self.maxDigits else { return }
            display = display == "0" ? "\(digit)" : display + "\(digit)"
        } else {
            display = "\(digit)"
            isTyping = true
        }
    }

    mutating func inputDecimal() {
        if hasError { allClear() }
        if !isTyping {
            display = "0."
            isTyping = true
        } else if !display.contains(".") {
            display += "."
        }
    }

    mutating func toggleSign() {
        guard !hasError, display != "0" else { return }
        display = display.hasPrefix("-") ? String(display.dropFirst()) : "-" + display
        if !isTyping, accumulator != nil { accumulator = currentValue }
    }

    mutating func percent() {
        guard !hasError else { return }
        display = format(currentValue / 100)
        isTyping = false
    }

    mutating func clear() {
        if clearTitle == "C" {
            display = "0"
            isTyping = false
        } else {
            allClear()
        }
    }

    mutating func allClear() {
        self = CalculatorEngine()
    }

    // MARK: - 运算

    mutating func inputOperation(_ op: Operation) {
        guard !hasError else { return }
        if let pending = pendingOperation, isTyping, let acc = accumulator {
            // 连续运算：先结算上一步
            guard let result = pending.apply(acc, currentValue) else { return fail() }
            accumulator = result
            display = format(result)
        } else if accumulator == nil || !isTyping && pendingOperation == nil {
            accumulator = currentValue
        }
        pendingOperation = op
        isTyping = false
        lastOperand = nil
        lastOperation = nil
    }

    mutating func equals() {
        guard !hasError else { return }
        if let op = pendingOperation, let acc = accumulator {
            let operand = isTyping ? currentValue : (lastOperand ?? currentValue)
            guard let result = op.apply(acc, operand) else { return fail() }
            lastOperand = operand
            lastOperation = op
            display = format(result)
            accumulator = nil
            pendingOperation = nil
        } else if let op = lastOperation, let operand = lastOperand {
            // 重复按 "=" 重复上一次运算
            guard let result = op.apply(currentValue, operand) else { return fail() }
            display = format(result)
        }
        isTyping = false
    }

    // MARK: - 辅助

    private var currentValue: Double {
        Double(display) ?? 0
    }

    private mutating func fail() {
        display = "错误"
        hasError = true
        accumulator = nil
        pendingOperation = nil
        isTyping = false
    }

    private func digitCount(_ s: String) -> Int {
        s.filter { $0.isNumber }.count
    }

    private func format(_ value: Double) -> String {
        guard value.isFinite else { return "错误" }
        if value == value.rounded(), abs(value) < 1e9 {
            return String(Int(value))
        }
        let formatter = NumberFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.usesGroupingSeparator = false
        if abs(value) >= 1e9 || (abs(value) < 1e-6 && value != 0) {
            formatter.numberStyle = .scientific
            formatter.maximumSignificantDigits = 6
            formatter.exponentSymbol = "e"
        } else {
            formatter.numberStyle = .decimal
            formatter.maximumSignificantDigits = Self.maxDigits
        }
        return formatter.string(from: NSNumber(value: value)) ?? "错误"
    }
}
