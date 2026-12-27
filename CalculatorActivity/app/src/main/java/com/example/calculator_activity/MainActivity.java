package com.example.calculator_activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    TextView tvDisplay;

    StringBuilder expression = new StringBuilder();

    boolean errorShown = false;
    boolean resultShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
    }

    public void onButtonClick(View view) {

        Button button = (Button) view;
        String value = button.getText().toString();

        if (value.equals("C")) {
            clearCalculator();
            return;
        }

        if (value.equals("⌫")) {
            backspace();
            return;
        }

        if (value.equals("=")) {
            calculateResult();
            return;
        }

        if (errorShown) {
            clearCalculator();
        }

        if (isOperator(value)) {
            addOperator(value);
        } else {
            addNumber(value);
        }

        updateDisplay();
    }

    private boolean isOperator(String value) {
        return value.equals("+") ||
                value.equals("-") ||
                value.equals("×") ||
                value.equals("÷");
    }

    private boolean isOperator(char value) {
        return value == '+' || value == '-' ||
                value == '×' || value == '÷';
    }

    private void addNumber(String value) {

        if (resultShown) {
            expression.setLength(0);
            resultShown = false;
        }

        if (value.equals(".")) {

            int lastOperator = -1;

            for (int i = expression.length() - 1; i >= 0; i--) {
                if (isOperator(expression.charAt(i))) {
                    if (expression.charAt(i) == '-' &&
                            (i == 0 || isOperator(expression.charAt(i - 1)))) {
                        continue;
                    }
                    lastOperator = i;
                    break;
                }
            }

            String currentNumber =
                    expression.substring(lastOperator + 1);

            if (currentNumber.contains(".")) {
                return;
            }

            if (currentNumber.isEmpty()) {
                expression.append("0");
            }
        }

        expression.append(value);
    }

    private void addOperator(String operator) {

        if (expression.length() == 0) {

            if (operator.equals("-")) {
                expression.append(operator);
            }

            return;
        }

        char last = expression.charAt(expression.length() - 1);

        if (isOperator(last)) {

            // Allow a negative number after another operator.
            if (operator.equals("-") && last != '-') {
                expression.append(operator);
                return;
            }

            // Replace an existing operator.
            expression.setCharAt(
                    expression.length() - 1,
                    operator.charAt(0));

        } else {
            expression.append(operator);
        }

        resultShown = false;
    }

    private void clearCalculator() {

        expression.setLength(0);
        errorShown = false;
        resultShown = false;

        tvDisplay.setText("0");
    }

    private void backspace() {

        if (errorShown || resultShown) {
            clearCalculator();
            return;
        }

        if (expression.length() > 0) {
            expression.deleteCharAt(expression.length() - 1);
        }

        updateDisplay();
    }

    private void updateDisplay() {

        if (expression.length() == 0) {
            tvDisplay.setText("0");
        } else {
            tvDisplay.setText(expression.toString());
        }
    }

    private void calculateResult() {

        if (expression.length() == 0) {
            return;
        }

        char last = expression.charAt(expression.length() - 1);

        if (isOperator(last)) {
            return;
        }

        try {

            String input = expression.toString()
                    .replace("×", "*")
                    .replace("÷", "/");

            ExpressionParser parser =
                    new ExpressionParser(input);

            double result = parser.parse();

            if (Double.isNaN(result) ||
                    Double.isInfinite(result)) {
                throw new ArithmeticException("Invalid result");
            }

            String answer = BigDecimal.valueOf(result)
                    .stripTrailingZeros()
                    .toPlainString();

            expression.setLength(0);
            expression.append(answer);

            tvDisplay.setText(answer);

            resultShown = true;

        } catch (Exception e) {

            tvDisplay.setText("Error");

            expression.setLength(0);
            errorShown = true;
            resultShown = false;
        }
    }

    // Arithmetic expression parser
    private static class ExpressionParser {

        private final String input;
        private int position = 0;

        ExpressionParser(String input) {
            this.input = input;
        }

        double parse() {

            double result = parseExpression();

            if (position != input.length()) {
                throw new IllegalArgumentException();
            }

            return result;
        }

        // Addition and subtraction
        private double parseExpression() {

            double value = parseTerm();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator == '+') {
                    position++;
                    value += parseTerm();

                } else if (operator == '-') {
                    position++;
                    value -= parseTerm();

                } else {
                    break;
                }
            }

            return value;
        }

        // Multiplication and division
        private double parseTerm() {

            double value = parseFactor();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator == '*') {
                    position++;
                    value *= parseFactor();

                } else if (operator == '/') {

                    position++;

                    double divisor = parseFactor();

                    if (divisor == 0.0) {
                        throw new ArithmeticException(
                                "Division by zero");
                    }

                    value /= divisor;

                } else {
                    break;
                }
            }

            return value;
        }

        // Numbers and negative values
        private double parseFactor() {

            if (position < input.length() &&
                    input.charAt(position) == '-') {

                position++;
                return -parseFactor();
            }

            if (position < input.length() &&
                    input.charAt(position) == '+') {

                position++;
                return parseFactor();
            }

            int start = position;
            boolean decimalFound = false;

            while (position < input.length()) {

                char ch = input.charAt(position);

                if (Character.isDigit(ch)) {
                    position++;

                } else if (ch == '.' && !decimalFound) {
                    decimalFound = true;
                    position++;

                } else {
                    break;
                }
            }

            if (start == position ||
                    input.charAt(position - 1) == '.') {
                throw new IllegalArgumentException();
            }

            return Double.parseDouble(
                    input.substring(start, position));
        }
    }
}
