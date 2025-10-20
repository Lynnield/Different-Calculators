package com.example.differentcalculator;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class BasicCalculatorFragment extends Fragment {
    private static final String TAG = "BasicCalculatorFragment";
    
    private TextView calcScreen;
    private String current = "";
    private boolean lastPressedEqual = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.basic_calculator_frag, container, false);
        
        calcScreen = view.findViewById(R.id.calcScreen);
        
        // Number buttons
        int[] numberIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, 
                          R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        
        for (int id : numberIds) {
            view.findViewById(id).setOnClickListener(numListener);
        }
        
        // Operator buttons
        view.findViewById(R.id.addButton).setOnClickListener(opAppendListener("+"));
        view.findViewById(R.id.subButton).setOnClickListener(opAppendListener("-"));
        view.findViewById(R.id.mulButton).setOnClickListener(opAppendListener("*"));
        view.findViewById(R.id.divButton).setOnClickListener(opAppendListener("/"));
        
        // Other buttons
        view.findViewById(R.id.dotButton).setOnClickListener(dotListener);
        view.findViewById(R.id.equalButton).setOnClickListener(equalListener);
        view.findViewById(R.id.clearButton).setOnClickListener(clearListener);
        view.findViewById(R.id.delButton).setOnClickListener(backspaceListener);
        view.findViewById(R.id.openParenButton).setOnClickListener(parenListener("("));
        view.findViewById(R.id.closeParenButton).setOnClickListener(parenListener(")"));
        
        return view;
    }

    private View.OnClickListener numListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (lastPressedEqual) {
                current = "";
                lastPressedEqual = false;
            }
            Button btn = (Button) v;
            current += btn.getText().toString();
            calcScreen.setText(current);
        }
    };

    private View.OnClickListener opAppendListener(final String op) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lastPressedEqual) lastPressedEqual = false;
                if (current.isEmpty()) {
                    if ("-".equals(op)) {
                        current += "-";
                        calcScreen.setText(current);
                    }
                    return;
                }
                char last = current.charAt(current.length() - 1);
                if (isOperator(last)) {
                    if ("-".equals(op) && (last == '*' || last == '/')) {
                        current += op;
                    } else {
                        current = current.substring(0, current.length() - 1) + op;
                    }
                } else {
                    current += op;
                }
                calcScreen.setText(current);
            }
        };
    }

    private View.OnClickListener dotListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (lastPressedEqual) {
                current = "";
                lastPressedEqual = false;
            }
            if (canAppendDot(current)) {
                current += ".";
                calcScreen.setText(current);
            }
        }
    };

    private View.OnClickListener equalListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            try {
                BigDecimal result = evaluateExpression(current);
                current = stripTrailingZeros(result);
                calcScreen.setText(current);
                lastPressedEqual = true;
            } catch (Exception e) {
                calcScreen.setText("Error");
                current = "";
                lastPressedEqual = true;
            }
        }
    };

    private View.OnClickListener clearListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            current = "";
            calcScreen.setText("0");
            lastPressedEqual = false;
        }
    };

    private View.OnClickListener backspaceListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (!current.isEmpty()) {
                current = current.substring(0, current.length() - 1);
                calcScreen.setText(current.isEmpty() ? "0" : current);
            }
        }
    };

    private View.OnClickListener parenListener(final String paren) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lastPressedEqual) {
                    current = "";
                    lastPressedEqual = false;
                }
                current += paren;
                calcScreen.setText(current);
            }
        };
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private boolean canAppendDot(String expr) {
        int i = expr.length() - 1;
        while (i >= 0) {
            char c = expr.charAt(i);
            if (c == '.') return false;
            if (isOperator(c) || c == '(' || c == ')') break;
            i--;
        }
        return true;
    }

    // Simple expression evaluator using recursive descent
    public BigDecimal evaluateExpression(String expr) throws Exception {
        if (expr == null || expr.trim().isEmpty()) {
            throw new Exception("Empty expression");
        }
        
        // Remove spaces and normalize
        expr = expr.replaceAll("\\s+", "");
        
        // Handle unary minus at the beginning
        if (expr.startsWith("-")) {
            expr = "0" + expr;
        }
        
        // Handle unary minus after operators
        expr = expr.replaceAll("([+\\-*/])\\-", "$1(0-");
        // Close any unclosed parentheses from unary minus
        int openParens = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') openParens++;
            else if (c == ')') openParens--;
        }
        for (int i = 0; i < openParens; i++) {
            expr += ")";
        }
        
        return evaluateExpression(expr, 0).value;
    }

    private ParseResult evaluateExpression(String expr, int start) throws Exception {
        ParseResult left = evaluateTerm(expr, start);
        
        while (left.pos < expr.length()) {
            char op = expr.charAt(left.pos);
            if (op == '+' || op == '-') {
                left.pos++;
                ParseResult right = evaluateTerm(expr, left.pos);
                
                if (op == '+') {
                    left.value = left.value.add(right.value);
                } else {
                    left.value = left.value.subtract(right.value);
                }
                left.pos = right.pos;
            } else {
                break;
            }
        }
        
        return left;
    }

    private ParseResult evaluateTerm(String expr, int start) throws Exception {
        ParseResult left = evaluateFactor(expr, start);
        
        while (left.pos < expr.length()) {
            char op = expr.charAt(left.pos);
            if (op == '*' || op == '/') {
                left.pos++;
                ParseResult right = evaluateFactor(expr, left.pos);
                
                if (op == '*') {
                    left.value = left.value.multiply(right.value);
                } else {
                    if (right.value.compareTo(BigDecimal.ZERO) == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    left.value = left.value.divide(right.value, 12, RoundingMode.HALF_UP);
                }
                left.pos = right.pos;
            } else {
                break;
            }
        }
        
        return left;
    }

    private ParseResult evaluateFactor(String expr, int start) throws Exception {
        if (start >= expr.length()) {
            throw new Exception("Unexpected end of expression");
        }
        
        char c = expr.charAt(start);
        
        if (c == '(') {
            ParseResult result = evaluateExpression(expr, start + 1);
            if (result.pos >= expr.length() || expr.charAt(result.pos) != ')') {
                throw new Exception("Mismatched parentheses");
            }
            result.pos++; // Skip closing parenthesis
            return result;
        } else if (c == '-') {
            ParseResult result = evaluateFactor(expr, start + 1);
            result.value = result.value.negate();
            return result;
        } else if (Character.isDigit(c) || c == '.') {
            return parseNumber(expr, start);
        } else {
            throw new Exception("Unexpected character: " + c);
        }
    }

    private ParseResult parseNumber(String expr, int start) throws Exception {
        StringBuilder sb = new StringBuilder();
        int pos = start;
        
        // Handle negative numbers
        if (pos < expr.length() && expr.charAt(pos) == '-') {
            sb.append('-');
            pos++;
        }
        
        // Parse digits and decimal point
        boolean hasDecimal = false;
        while (pos < expr.length()) {
            char c = expr.charAt(pos);
            if (Character.isDigit(c)) {
                sb.append(c);
                pos++;
            } else if (c == '.' && !hasDecimal) {
                sb.append(c);
                hasDecimal = true;
                pos++;
            } else {
                break;
            }
        }
        
        if (sb.length() == 0 || (sb.length() == 1 && sb.charAt(0) == '-')) {
            throw new Exception("Invalid number");
        }
        
        try {
            BigDecimal value = new BigDecimal(sb.toString());
            return new ParseResult(value, pos);
        } catch (NumberFormatException e) {
            throw new Exception("Invalid number: " + sb.toString());
        }
    }

    private String stripTrailingZeros(BigDecimal bd) {
        if (bd == null) return "0";
        bd = bd.stripTrailingZeros();
        if (bd.scale() < 0) bd = bd.setScale(0);
        return bd.toPlainString();
    }

    // Helper class for parsing results
    private static class ParseResult {
        BigDecimal value;
        int pos;
        
        ParseResult(BigDecimal value, int pos) {
            this.value = value;
            this.pos = pos;
        }
    }
}