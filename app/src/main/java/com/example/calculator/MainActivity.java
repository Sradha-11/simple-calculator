package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    TextView tvInput;
    String input = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvInput = findViewById(R.id.tvInput);

        int[] numberButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn7, R.id.btn8, R.id.btn9
        };

        int[] operatorButtons = {
                R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply,
                R.id.btnDivide, R.id.btnDot, R.id.btnPercent
        };

        // Numbers
        for (int id : numberButtons) {
            findViewById(id).setOnClickListener(v -> {
                Button b = (Button) v;
                input += b.getText().toString();
                tvInput.setText(input);
            });
        }

        // Operators
        for (int id : operatorButtons) {
            findViewById(id).setOnClickListener(v -> {
                Button b = (Button) v;
                if (!input.isEmpty()) {
                    input += b.getText().toString();
                    tvInput.setText(input);
                }
            });
        }

        // Clear button
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            input = "";
            tvInput.setText("0");
        });

        // Cut button
        findViewById(R.id.btnCut).setOnClickListener(v -> {
            if (!input.isEmpty()) {
                input = input.substring(0, input.length() - 1);
                tvInput.setText(input.isEmpty() ? "0" : input);
            }
        });

        // Equals button
        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            try {
                String expr = input.replaceAll("%", "*0.01");
                double result = evaluate(expr);

                // Display result without .0 if integer
                if (result == (long) result) {
                    tvInput.setText(String.valueOf((long) result));
                    input = String.valueOf((long) result);
                } else {
                    tvInput.setText(String.valueOf(result));
                    input = String.valueOf(result);
                }
            } catch (Exception e) {
                tvInput.setText("Error");
                input = "";
            }
        });
    }

    // 🔹 Custom expression evaluator (supports + - * / .)
    private double evaluate(String expression) {
        char[] tokens = expression.toCharArray();

        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < tokens.length; i++) {
            // Skip spaces
            if (tokens[i] == ' ')
                continue;

            // Number (may have multiple digits or decimal)
            if ((tokens[i] >= '0' && tokens[i] <= '9') || tokens[i] == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < tokens.length &&
                        ((tokens[i] >= '0' && tokens[i] <= '9') || tokens[i] == '.')) {
                    sb.append(tokens[i++]);
                }
                i--; // step back
                values.push(Double.parseDouble(sb.toString()));
            }

            // Operator
            else if (tokens[i] == '+' || tokens[i] == '-' ||
                    tokens[i] == '*' || tokens[i] == '/') {
                while (!ops.isEmpty() && hasPrecedence(tokens[i], ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(tokens[i]);
            }
        }

        // Apply remaining ops
        while (!ops.isEmpty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        return values.pop();
    }

    private boolean hasPrecedence(char op1, char op2) {
        if ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-'))
            return false;
        else
            return true;
    }

    private double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new UnsupportedOperationException("Divide by zero");
                return a / b;
        }
        return 0;
    }
}
