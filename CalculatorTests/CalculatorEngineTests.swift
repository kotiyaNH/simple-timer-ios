import XCTest
@testable import Calculator

final class CalculatorEngineTests: XCTestCase {
    private func run(_ steps: (inout CalculatorEngine) -> Void) -> String {
        var e = CalculatorEngine()
        steps(&e)
        return e.display
    }

    func testAddition() {
        XCTAssertEqual(run { $0.inputDigit(2); $0.inputOperation(.add); $0.inputDigit(3); $0.equals() }, "5")
    }

    func testChainedOperations() {
        XCTAssertEqual(run {
            $0.inputDigit(2); $0.inputOperation(.add); $0.inputDigit(3)
            $0.inputOperation(.multiply); $0.inputDigit(4); $0.equals()
        }, "20")
    }

    func testDecimal() {
        XCTAssertEqual(run {
            $0.inputDigit(1); $0.inputDecimal(); $0.inputDigit(5)
            $0.inputOperation(.multiply); $0.inputDigit(2); $0.equals()
        }, "3")
    }

    func testDivideByZero() {
        XCTAssertEqual(run { $0.inputDigit(5); $0.inputOperation(.divide); $0.inputDigit(0); $0.equals() }, "错误")
    }

    func testRepeatedEquals() {
        XCTAssertEqual(run {
            $0.inputDigit(2); $0.inputOperation(.add); $0.inputDigit(3)
            $0.equals(); $0.equals()
        }, "8")
    }

    func testChangeOperator() {
        XCTAssertEqual(run {
            $0.inputDigit(6); $0.inputOperation(.add); $0.inputOperation(.subtract)
            $0.inputDigit(2); $0.equals()
        }, "4")
    }

    func testPercentAndSign() {
        XCTAssertEqual(run { $0.inputDigit(5); $0.inputDigit(0); $0.percent() }, "0.5")
        XCTAssertEqual(run { $0.inputDigit(7); $0.toggleSign() }, "-7")
    }

    func testClearBehavior() {
        var e = CalculatorEngine()
        e.inputDigit(9)
        XCTAssertEqual(e.clearTitle, "C")
        e.clear()
        XCTAssertEqual(e.display, "0")
        XCTAssertEqual(e.clearTitle, "AC")
    }

    func testDigitLimit() {
        var e = CalculatorEngine()
        for _ in 0..<12 { e.inputDigit(1) }
        XCTAssertEqual(e.display, "111111111")
    }
}
