package org.example;

import java.util.Objects;

/**
 * 分数类，支持分数的各种运算和格式化
 * 功能包括：
 * 1. 支持自然数、真分数、带分数的表示和运算
 * 2. 自动约分和规范化
 * 3. 四则运算（加、减、乘、除）
 * 4. 比较和相等性判断
 */
public class Fraction implements Comparable<Fraction> {
    private int numerator;   // 分子
    private int denominator; // 分母

    /**
     * 构造函数：通过分子和分母创建分数
     *
     * @param numerator   分子
     * @param denominator 分母（不能为0）
     * @throws IllegalArgumentException 如果分母为0
     */
    public Fraction(int numerator, int denominator) {
        if (denominator == 0) {
            throw new IllegalArgumentException("分母不能为零");
        }
        this.numerator = numerator;
        this.denominator = denominator;
        simplify(); // 创建后立即约分
    }

    /**
     * 构造函数：通过整数创建分数（分母为1）
     *
     * @param wholeNumber 整数
     */
    public Fraction(int wholeNumber) {
        this.numerator = wholeNumber;
        this.denominator = 1;
    }

    /**
     * 从字符串解析分数（支持自然数、真分数、带分数）
     * 支持的格式：
     * - 自然数："5" -> 5/1
     * - 真分数："3/5" -> 3/5
     * - 带分数："2'3/8" -> 19/8
     *
     * @param str 分数字符串
     * @return 对应的Fraction对象
     * @throws NumberFormatException 如果字符串格式不正确
     */
    public static Fraction parseFraction(String str) {
        if (str.contains("'")) {
            // 带分数格式：2'3/8 -> 2 + 3/8 = 19/8
            String[] parts = str.split("'");
            int whole = Integer.parseInt(parts[0]);
            String[] fractionParts = parts[1].split("/");
            int num = Integer.parseInt(fractionParts[0]);
            int den = Integer.parseInt(fractionParts[1]);
            return new Fraction(whole * den + num, den);
        } else if (str.contains("/")) {
            // 真分数格式：3/5 -> 3/5
            String[] parts = str.split("/");
            int num = Integer.parseInt(parts[0]);
            int den = Integer.parseInt(parts[1]);
            return new Fraction(num, den);
        } else {
            // 自然数格式：5 -> 5/1
            return new Fraction(Integer.parseInt(str));
        }
    }

    /**
     * 约分方法：将分数化为最简形式
     * 例如：4/8 -> 1/2，-2/-4 -> 1/2
     */
    private void simplify() {
        if (numerator == 0) {
            denominator = 1; // 0/x 简化为 0/1
            return;
        }

        // 计算最大公约数进行约分
        int gcd = gcd(Math.abs(numerator), Math.abs(denominator));
        numerator /= gcd;
        denominator /= gcd;

        // 确保分母为正数
        if (denominator < 0) {
            numerator = -numerator;
            denominator = -denominator;
        }
    }

    /**
     * 计算最大公约数（GCD）
     * 使用欧几里得算法
     *
     * @param a 第一个数
     * @param b 第二个数
     * @return a和b的最大公约数
     */
    private int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    /**
     * 分数加法
     * 公式：a/b + c/d = (a*d + b*c)/(b*d)
     *
     * @param other 另一个分数
     * @return 两个分数的和
     */
    public Fraction add(Fraction other) {
        int newNumerator = this.numerator * other.denominator + other.numerator * this.denominator;
        int newDenominator = this.denominator * other.denominator;
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 分数减法
     * 公式：a/b - c/d = (a*d - b*c)/(b*d)
     *
     * @param other 另一个分数
     * @return 两个分数的差
     */
    public Fraction subtract(Fraction other) {
        int newNumerator = this.numerator * other.denominator - other.numerator * this.denominator;
        int newDenominator = this.denominator * other.denominator;
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 分数乘法
     * 公式：a/b * c/d = (a*c)/(b*d)
     *
     * @param other 另一个分数
     * @return 两个分数的乘积
     */
    public Fraction multiply(Fraction other) {
        int newNumerator = this.numerator * other.numerator;
        int newDenominator = this.denominator * other.denominator;
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 分数除法
     * 公式：a/b ÷ c/d = (a*d)/(b*c)
     *
     * @param other 另一个分数（除数）
     * @return 两个分数的商
     * @throws ArithmeticException 如果除数为0
     */
    public Fraction divide(Fraction other) {
        if (other.numerator == 0) {
            throw new ArithmeticException("除零错误");
        }
        int newNumerator = this.numerator * other.denominator;
        int newDenominator = this.denominator * other.numerator;
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * 判断是否为真分数
     * 真分数定义：分子绝对值小于分母
     *
     * @return 如果是真分数返回true，否则返回false
     */
    public boolean isProperFraction() {
        return Math.abs(numerator) < denominator;
    }


    @Override
    public String toString() {
        if (denominator == 1) {
            return String.valueOf(numerator); // 整数形式
        }

        if (Math.abs(numerator) < denominator) {
            return numerator + "/" + denominator; // 真分数形式
        }

        // 带分数形式
        int whole = numerator / denominator;
        int remainder = Math.abs(numerator % denominator);
        return whole + "'" + remainder + "/" + denominator;
    }

    /**
     * 判断两个分数是否相等
     * 注意：1/2 和 2/4 被认为是相等的
     *
     * @param obj 要比较的对象
     * @return 如果相等返回true，否则返回false
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Fraction fraction = (Fraction) obj;
        // 比较约分后的分子和分母
        return numerator == fraction.numerator && denominator == fraction.denominator;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numerator, denominator);
    }

    /**
     * 比较两个分数的大小
     * 通过交叉相乘来避免浮点数精度问题
     *
     * @param other 要比较的分数
     * @return 如果当前分数小于other返回负数，等于返回0，大于返回正数
     */
    @Override
    public int compareTo(Fraction other) {
        long value1 = (long) this.numerator * other.denominator;
        long value2 = (long) other.numerator * this.denominator;
        return Long.compare(value1, value2);
    }


    public int getNumerator() {
        return numerator;
    }


    public int getDenominator() {
        return denominator;
    }
}