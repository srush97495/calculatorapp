package com.example.calculatorapp;




import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    TextView tvResult;
    String input = "";
    boolean lastWasDot = false;
    boolean openBracket = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
    }

    // ================= NUMBER CLICK =================
    public void onNumberClick(View view) {
        Button btn = (Button) view;
        input += btn.getText().toString();
        tvResult.setText(input);
        lastWasDot = false;
    }

    // ================= OPERATOR CLICK =================
    public void onOperatorClick(View view) {
        Button btn = (Button) view;

        if (input.isEmpty()) return;

        String op = btn.getText().toString();

        if (isLastCharOperator()) {
            input = input.substring(0, input.length() - 1);
        }

        input += op;
        tvResult.setText(input);
        lastWasDot = false;
    }

    // ================= DOT CLICK =================
    public void onDotClick(View view) {

        if (!lastWasDot) {
            input += ".";
            tvResult.setText(input);
            lastWasDot = true;
        }
    }

    // ================= CLEAR =================
    public void onClearClick(View view) {
        input = "";
        tvResult.setText("0");
    }

    // ================= BACKSPACE =================
    public void onBackspaceClick(View view) {

        if (!input.isEmpty()) {
            input = input.substring(0, input.length() - 1);
            tvResult.setText(input.isEmpty() ? "0" : input);
        }
    }

    // ================= BRACKET CLICK =================
    public void onBracketClick(View view) {

        if (openBracket) {
            input += "(";
        } else {
            input += ")";
        }

        openBracket = !openBracket;
        tvResult.setText(input);
    }

    // ================= PERCENT =================
    public void onPercentClick(View view) {
        if (input.isEmpty()) return;

        try {
            double value = evaluateExpression(input);
            value = value / 100;
            input = String.valueOf(value);
            tvResult.setText(input);
        } catch (Exception e) {
            tvResult.setText("Error");
            input = "";
        }
    }

    // ================= EQUAL =================
    public void onEqualClick(View view) {

        if (input.isEmpty()) return;

        try {
            double result = evaluateExpression(input);
            input = String.valueOf(result);
            tvResult.setText(input);
        } catch (Exception e) {
            tvResult.setText("Error");
            input = "";
        }
    }

    // ================= CHECK OPERATOR =================
    private boolean isLastCharOperator() {
        char last = input.charAt(input.length() - 1);
        return last == '+' || last == '-' || last == '*' || last == '/';
    }

    // ================= EXPRESSION EVALUATOR =================
    public double evaluateExpression(String expression) {

        Stack<Double> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {

            char ch = expression.charAt(i);

            if (Character.isDigit(ch) || ch == '.') {

                StringBuilder sb = new StringBuilder();

                while (i < expression.length() &&
                        (Character.isDigit(expression.charAt(i)) ||
                                expression.charAt(i) == '.')) {

                    sb.append(expression.charAt(i++));
                }

                numbers.push(Double.parseDouble(sb.toString()));
                i--;
            }

            else if (ch == '(') {
                operators.push(ch);
            }

            else if (ch == ')') {

                while (operators.peek() != '(') {
                    numbers.push(applyOperator(
                            operators.pop(),
                            numbers.pop(),
                            numbers.pop()));
                }
                operators.pop();
            }

            else if (isOperator(ch)) {

                while (!operators.isEmpty() &&
                        precedence(ch) <= precedence(operators.peek())) {

                    numbers.push(applyOperator(
                            operators.pop(),
                            numbers.pop(),
                            numbers.pop()));
                }

                operators.push(ch);
            }
        }

        while (!operators.isEmpty()) {
            numbers.push(applyOperator(
                    operators.pop(),
                    numbers.pop(),
                    numbers.pop()));
        }

        return numbers.pop();
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/';
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private double applyOperator(char op, double b, double a) {

        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new ArithmeticException("Divide by zero");
                return a / b;
        }
        return 0;
    }
}