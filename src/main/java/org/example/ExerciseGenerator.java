package org.example;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 四则运算题目生成器
 * 主要功能：
 * 1. 生成符合要求的小学四则运算题目
 * 2. 确保题目不重复、不产生负数、除法结果为真分数
 * 3. 支持题目批改和统计
 */
public class ExerciseGenerator {
    private final int range;                 // 数值范围（不包括该值）
    private final Random random;             // 随机数生成器
    private final Set<String> generatedExpressions; // 已生成表达式的规范化字符串集合（用于去重）

    // 支持的运算符
    private static final String[] OPERATORS = {"+", "-", "×", "÷"};

    /**
     * 构造函数
     * @param range 数值范围（自然数、真分数分母的范围）
     */
    public ExerciseGenerator(int range) {
        this.range = range;
        this.random = new Random();
        this.generatedExpressions = new HashSet<>();
    }

    /**
     * 生成指定数量的不重复题目
     * 采用尝试机制，避免无效表达式和重复表达式
     * @param count 要生成的题目数量
     * @return 题目列表
     * @throws RuntimeException 如果无法生成足够的不重复题目
     */
    public List<Exercise> generateExercises(int count) {
        List<Exercise> exercises = new ArrayList<>();
        int attempts = 0;
        int maxAttempts = count * 100; // 最大尝试次数，防止无限循环

        while (exercises.size() < count && attempts < maxAttempts) {
            attempts++;
            try {
                Exercise exercise = generateValidExercise();
                String normalized = exercise.getExpressionNode().getNormalizedString();

                // 检查是否重复
                if (!generatedExpressions.contains(normalized)) {
                    generatedExpressions.add(normalized);
                    exercises.add(exercise);
                    System.out.println("成功生成第 " + exercises.size() + " 道题目");
                }
            } catch (IllegalArgumentException | ArithmeticException e) {
                // 忽略无效表达式，继续生成下一个
                // System.out.println("跳过无效表达式: " + e.getMessage());
            }
        }

        // 检查是否成功生成足够题目
        if (exercises.size() < count) {
            throw new RuntimeException("无法生成指定数量的不重复题目。"
                    + "已生成: " + exercises.size() + "/" + count + "。"
                    + "请增大数值范围或减少题目数量");
        }

        return exercises;
    }

    /**
     * 生成一个有效的题目
     * 确保满足所有约束条件：
     * 1. 运算符数量不超过3个
     * 2. 不产生负数
     * 3. 除法结果为真分数
     * @return 有效的题目对象
     */
    private Exercise generateValidExercise() {
        // 随机决定运算符数量（1-3个）
        int operatorCount = random.nextInt(3) + 1;
        ExpressionNode expression = generateExpressionTree(operatorCount);
        Fraction answer = calculateExpression(expression);

        return new Exercise(expression, answer);
    }

    /**
     * 递归生成表达式树
     * @param depth 当前递归深度（决定运算符数量）
     * @return 表达式树的根节点
     */
    private ExpressionNode generateExpressionTree(int depth) {
        // 终止条件：深度为0或随机决定生成数字
        if (depth == 0 || random.nextDouble() < 0.3) {
            return new ExpressionNode(generateNumberString());
        }

        // 随机选择运算符
        String operator = OPERATORS[random.nextInt(OPERATORS.length)];

        // 随机分配左右子树的深度
        int leftDepth = random.nextInt(depth);
        int rightDepth = depth - 1 - leftDepth;

        // 递归生成左右子树
        ExpressionNode left = generateExpressionTree(leftDepth);
        ExpressionNode right = generateExpressionTree(rightDepth);

        // 根据运算符类型进行特殊处理
        if (operator.equals("-")) {
            // 减法：确保左操作数不小于右操作数，避免负数
            Fraction leftVal = calculateExpression(left);
            Fraction rightVal = calculateExpression(right);
            if (leftVal.compareTo(rightVal) < 0) {
                // 交换操作数确保不产生负数
                ExpressionNode temp = left;
                left = right;
                right = temp;
            }
        } else if (operator.equals("÷")) {
            // 除法：确保除数不为零且结果为真分数
            Fraction rightVal = calculateExpression(right);
            if (rightVal.getNumerator() == 0) {
                // 除数为零，重新生成右操作数
                right = generateExpressionTree(0);
            } else {
                // 检查除法结果是否为真分数
                Fraction leftVal = calculateExpression(left);
                Fraction result = leftVal.divide(rightVal);
                if (!result.isProperFraction()) {
                    // 结果不是真分数，重新生成整个表达式
                    return generateExpressionTree(depth);
                }
            }
        }

        return new ExpressionNode(operator, left, right);
    }

    /**
     * 生成数字字符串（自然数或分数）
     * @return 数字的字符串表示
     */
    private String generateNumberString() {
        if (random.nextDouble() < 0.3) {
            // 30%概率生成分数
            int denominator = random.nextInt(range - 2) + 2; // 分母范围：2到range-1
            int numerator = random.nextInt(denominator - 1) + 1; // 分子范围：1到分母-1

            // 20%概率生成带分数
            if (random.nextDouble() < 0.2 && numerator * 2 < denominator) {
                int whole = random.nextInt(Math.min(2, range / denominator)) + 1;
                return whole + "'" + numerator + "/" + denominator;
            } else {
                return numerator + "/" + denominator;
            }
        } else {
            // 70%概率生成自然数
            return String.valueOf(random.nextInt(range));
        }
    }

    /**
     * 递归计算表达式的值
     * @param node 表达式树节点
     * @return 表达式的计算结果
     * @throws IllegalArgumentException 如果表达式无效（如产生负数）
     * @throws ArithmeticException 如果出现除零错误
     */
    private Fraction calculateExpression(ExpressionNode node) {
        // 基础情况：数字节点
        if (!node.isOperator()) {
            return Fraction.parseFraction(node.getValue());
        }

        // 递归计算左右子树
        Fraction left = calculateExpression(node.getLeft());
        Fraction right = calculateExpression(node.getRight());

        // 根据运算符进行计算
        switch (node.getValue()) {
            case "+":
                return left.add(right);
            case "-":
                // 检查减法结果是否为负数
                if (left.compareTo(right) < 0) {
                    throw new IllegalArgumentException("减法结果不能为负数: " + left + " - " + right);
                }
                return left.subtract(right);
            case "×":
                return left.multiply(right);
            case "÷":
                // 检查除数是否为零
                if (right.getNumerator() == 0) {
                    throw new ArithmeticException("除零错误");
                }
                Fraction result = left.divide(right);
                // 检查除法结果是否为真分数
                if (!result.isProperFraction()) {
                    throw new IllegalArgumentException("除法结果必须为真分数: " + left + " ÷ " + right + " = " + result);
                }
                return result;
            default:
                throw new IllegalArgumentException("未知运算符: " + node.getValue());
        }
    }

    /**
     * 批改答案：比较用户答案和正确答案
     * @param exercises 题目列表（带编号）
     * @param answers 答案列表（带编号）
     * @return 批改结果
     */
    public static GradingResult gradeExercises(List<String> exercises, List<String> answers) {
        List<Integer> correctIndices = new ArrayList<>();
        List<Integer> wrongIndices = new ArrayList<>();

        for (int i = 0; i < exercises.size(); i++) {
            try {
                // 解析题目和答案
                String exercise = parseExerciseLine(exercises.get(i));
                String userAnswer = parseAnswerLine(answers.get(i));

                // 计算正确答案
                Fraction correctAnswer = evaluateExpression(exercise);
                Fraction userAnswerFraction = Fraction.parseFraction(userAnswer);

                // 比较答案
                if (correctAnswer.equals(userAnswerFraction)) {
                    correctIndices.add(i + 1); // 题目编号从1开始
                } else {
                    wrongIndices.add(i + 1);
                }
            } catch (Exception e) {
                // 解析或计算出错，视为错误答案
                wrongIndices.add(i + 1);
            }
        }

        return new GradingResult(correctIndices, wrongIndices);
    }

    /**
     * 解析题目行，提取表达式部分
     * 格式： "1. 1 + 2 ="
     * @param line 题目行
     * @return 纯表达式字符串
     */
    private static String parseExerciseLine(String line) {
        String[] parts = line.split("\\.");
        if (parts.length < 2) {
            throw new IllegalArgumentException("无效的题目格式: " + line);
        }
        String expression = parts[1].trim();
        return expression.substring(0, expression.length() - 1).trim(); // 移除等号
    }

    /**
     * 解析答案行，提取答案部分
     * 格式： "1. 3"
     * @param line 答案行
     * @return 纯答案字符串
     */
    private static String parseAnswerLine(String line) {
        String[] parts = line.split("\\.");
        if (parts.length < 2) {
            throw new IllegalArgumentException("无效的答案格式: " + line);
        }
        return parts[1].trim();
    }

    /**
     * 计算表达式值（用于批改）
     * 简化实现：实际应用中应该使用完整的表达式解析器
     * @param expression 表达式字符串
     * @return 计算结果
     */
    private static Fraction evaluateExpression(String expression) {
        // 移除所有空格
        String cleanExpr = expression.replace(" ", "");
        return parseExpression(cleanExpr);
    }

    /**
     * 简化的表达式解析器
     * 注意：这是一个简化实现，只处理基本的两操作数情况
     * 完整实现应该使用递归下降或调度场算法
     * @param expr 表达式字符串
     * @return 计算结果
     */
    private static Fraction parseExpression(String expr) {
        // 查找最外层的运算符（考虑优先级）
        int plusIndex = expr.lastIndexOf('+');
        int minusIndex = expr.lastIndexOf('-');
        int multiplyIndex = expr.lastIndexOf('×');
        int divideIndex = expr.lastIndexOf('÷');

        // 按优先级处理运算符
        if (divideIndex != -1) {
            return parseBinaryOperation(expr, divideIndex, "÷");
        } else if (multiplyIndex != -1) {
            return parseBinaryOperation(expr, multiplyIndex, "×");
        } else if (minusIndex != -1) {
            return parseBinaryOperation(expr, minusIndex, "-");
        } else if (plusIndex != -1) {
            return parseBinaryOperation(expr, plusIndex, "+");
        } else {
            // 没有运算符，直接解析为分数
            return Fraction.parseFraction(expr);
        }
    }

    /**
     * 解析二元运算
     * @param expr 表达式字符串
     * @param opIndex 运算符位置
     * @param operator 运算符
     * @return 运算结果
     */
    private static Fraction parseBinaryOperation(String expr, int opIndex, String operator) {
        String leftStr = expr.substring(0, opIndex);
        String rightStr = expr.substring(opIndex + 1);

        Fraction left = parseExpression(leftStr);
        Fraction right = parseExpression(rightStr);

        switch (operator) {
            case "+": return left.add(right);
            case "-": return left.subtract(right);
            case "×": return left.multiply(right);
            case "÷": return left.divide(right);
            default: throw new IllegalArgumentException("未知运算符: " + operator);
        }
    }
}

/**
 * 题目类：封装题目表达式和答案
 */
class Exercise {
    private final ExpressionNode expressionNode; // 表达式树
    private final Fraction answer;               // 正确答案

    /**
     * 构造函数
     * @param expressionNode 表达式树
     * @param answer 正确答案
     */
    public Exercise(ExpressionNode expressionNode, Fraction answer) {
        this.expressionNode = expressionNode;
        this.answer = answer;
    }

    /**
     * 获取格式化的表达式字符串
     * @return 可读的表达式字符串
     */
    public String getExpression() {
        return expressionNode.toDisplayString();
    }

    /**
     * 获取答案字符串
     * @return 答案的字符串表示
     */
    public String getAnswer() {
        return answer.toString();
    }

    /**
     * 获取表达式树（用于重复检测）
     * @return 表达式树节点
     */
    public ExpressionNode getExpressionNode() {
        return expressionNode;
    }
}

/**
 * 批改结果类：封装批改统计信息
 */
class GradingResult {
    private final List<Integer> correctIndices; // 正确答案的题目编号
    private final List<Integer> wrongIndices;   // 错误答案的题目编号

    /**
     * 构造函数
     * @param correctIndices 正确的题目编号列表
     * @param wrongIndices 错误的题目编号列表
     */
    public GradingResult(List<Integer> correctIndices, List<Integer> wrongIndices) {
        this.correctIndices = new ArrayList<>(correctIndices);
        this.wrongIndices = new ArrayList<>(wrongIndices);
    }


    public List<Integer> getCorrectIndices() { return correctIndices; }
    public List<Integer> getWrongIndices() { return wrongIndices; }

    /**
     * 生成批改报告字符串
     * 格式： "Correct: 5 (1, 3, 5, 7, 9)\nWrong: 5 (2, 4, 6, 8, 10)"
     * @return 格式化的批改报告
     */
    public String toGradeString() {
        String correctStr = correctIndices.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        String wrongStr = wrongIndices.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        return String.format("Correct: %d (%s)\nWrong: %d (%s)",
                correctIndices.size(), correctStr,
                wrongIndices.size(), wrongStr);
    }
}
