package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * 主程序 - 命令行接口
 * 功能：
 * 1. 解析命令行参数
 * 2. 根据参数调用生成模式或批改模式
 * 3. 处理文件输入输出
 * 4. 提供用户帮助信息
 */
public class Main {

    /**
     * 主方法 - 程序入口点
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 检查是否有参数
        if (args.length == 0) {
            printHelp();
            return;
        }

        try {
            // 解析命令行参数
            Map<String, String> params = parseArguments(args);

            // 根据参数选择模式
            if (params.containsKey("r") && params.containsKey("n")) {
                // 生成模式：-n 题目数量 -r 数值范围
                generateMode(params);
            } else if (params.containsKey("e") && params.containsKey("a")) {
                // 批改模式：-e 题目文件 -a 答案文件
                gradeMode(params);
            } else {
                // 参数不完整，显示帮助
                printHelp();
            }

        } catch (Exception e) {
            // 异常处理
            System.err.println("错误: " + e.getMessage());
            System.err.println("使用 -h 查看帮助信息");
            // printHelp();
        }
    }

    /**
     * 解析命令行参数
     * 支持的参数：
     * -n: 题目数量
     * -r: 数值范围
     * -e: 题目文件路径
     * -a: 答案文件路径
     *
     * @param args 命令行参数数组
     * @return 参数映射表
     */
    private static Map<String, String> parseArguments(String[] args) {
        Map<String, String> params = new HashMap<>();

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-n":
                    if (i + 1 < args.length) {
                        params.put("n", args[++i]); // 获取下一个参数作为值
                    } else {
                        throw new IllegalArgumentException("参数 -n 需要指定题目数量");
                    }
                    break;
                case "-r":
                    if (i + 1 < args.length) {
                        params.put("r", args[++i]);
                    } else {
                        throw new IllegalArgumentException("参数 -r 需要指定数值范围");
                    }
                    break;
                case "-e":
                    if (i + 1 < args.length) {
                        params.put("e", args[++i]);
                    } else {
                        throw new IllegalArgumentException("参数 -e 需要指定题目文件路径");
                    }
                    break;
                case "-a":
                    if (i + 1 < args.length) {
                        params.put("a", args[++i]);
                    } else {
                        throw new IllegalArgumentException("参数 -a 需要指定答案文件路径");
                    }
                    break;
                case "-h":
                case "--help":
                    printHelp();
                    System.exit(0);
                    break;
                default:
                    throw new IllegalArgumentException("未知参数: " + args[i]);
            }
        }

        return params;
    }

    /**
     * 生成模式：生成题目和答案文件
     *
     * @param params 参数映射表（包含n和r）
     */
    private static void generateMode(Map<String, String> params) {
        // 解析参数
        int range = Integer.parseInt(params.get("r"));
        int count = Integer.parseInt(params.get("n"));

        // 参数验证
        if (range <= 0 || count <= 0) {
            throw new IllegalArgumentException("参数必须为正整数");
        }
        if (count > 10000) {
            throw new IllegalArgumentException("题目数量不能超过10000");
        }

        System.out.println("开始生成 " + count + " 道题目，数值范围: " + range);

        // 创建生成器并生成题目
        ExerciseGenerator generator = new ExerciseGenerator(range);
        List<Exercise> exercises = generator.generateExercises(count);

        // 写入文件
        writeExercisesToFile(exercises, "Exercises.txt");
        writeAnswersToFile(exercises, "Answers.txt");

        System.out.println("成功生成 " + count + " 道题目");
        System.out.println("题目文件: Exercises.txt");
        System.out.println("答案文件: Answers.txt");
    }

    /**
     * 批改模式：比较用户答案和正确答案
     *
     * @param params 参数映射表（包含e和a）
     * @throws IOException 文件读写错误
     */
    private static void gradeMode(Map<String, String> params) throws IOException {
        // 解析参数
        String exerciseFile = params.get("e");
        String answerFile = params.get("a");

        // 检查文件是否存在
        if (!Files.exists(Paths.get(exerciseFile))) {
            throw new FileNotFoundException("题目文件不存在: " + exerciseFile);
        }
        if (!Files.exists(Paths.get(answerFile))) {
            throw new FileNotFoundException("答案文件不存在: " + answerFile);
        }

        System.out.println("开始批改题目...");
        System.out.println("题目文件: " + exerciseFile);
        System.out.println("答案文件: " + answerFile);

        // 读取文件内容
        List<String> exercises = Files.readAllLines(Paths.get(exerciseFile));
        List<String> answers = Files.readAllLines(Paths.get(answerFile));

        // 检查文件行数是否匹配
        if (exercises.size() != answers.size()) {
            throw new IllegalArgumentException("题目文件和答案文件行数不匹配: "
                    + exercises.size() + " != " + answers.size());
        }

        // 进行批改
        GradingResult result = ExerciseGenerator.gradeExercises(exercises, answers);

        // 写入批改结果
        Files.write(Paths.get("Grade.txt"), result.toGradeString().getBytes());

        System.out.println("批改完成");
    }

    /**
     * 写入题目文件
     * @param exercises 题目列表
     * @param filename 文件名
     */
    private static void writeExercisesToFile(List<Exercise> exercises, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, StandardCharsets.UTF_8))) {
            for (int i = 0; i < exercises.size(); i++) {
                // 格式：1. 表达式 =
                writer.printf("%d. %s =%n", i + 1, exercises.get(i).getExpression());
            }
            writer.flush(); // 确保数据写入磁盘
        } catch (IOException e) {
            throw new RuntimeException("写入题目文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 写入答案文件
     * @param exercises 题目列表（包含答案）
     * @param filename 文件名
     */
    private static void writeAnswersToFile(List<Exercise> exercises, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, StandardCharsets.UTF_8))) {
            for (int i = 0; i < exercises.size(); i++) {
                // 格式：1. 答案
                writer.printf("%d. %s%n", i + 1, exercises.get(i).getAnswer());
            }
            writer.flush(); // 确保数据写入磁盘
        } catch (IOException e) {
            throw new RuntimeException("写入答案文件失败: " + e.getMessage(), e);
        }
    }

    /**
     * 打印帮助信息
     * 显示程序的用法、参数说明和示例
     */
    private static void printHelp() {
        System.out.println("==================================================");
        System.out.println("           小学四则运算题目生成器");
        System.out.println("==================================================");
        System.out.println();
        System.out.println("功能描述：");
        System.out.println("  生成符合小学教学要求的四则运算题目，支持自然数、真分数和带分数");
        System.out.println("  确保题目不重复、不产生负数、除法结果为真分数");
        System.out.println();
        System.out.println("使用方法：");
        System.out.println("  1. 生成题目模式：");
        System.out.println("     java Main -n <题目数量> -r <数值范围>");
        System.out.println();
        System.out.println("  2. 批改答案模式：");
        System.out.println("     java Main -e <题目文件> -a <答案文件>");
        System.out.println();
        System.out.println("参数说明：");
        System.out.println("  -n, --number   生成题目的数量 (1-10000)");
        System.out.println("  -r, --range    数值范围（自然数、真分数分母的范围）");
        System.out.println("  -e, --exercise 题目文件路径（用于批改模式）");
        System.out.println("  -a, --answer   答案文件路径（用于批改模式）");
        System.out.println("  -h, --help     显示此帮助信息");
        System.out.println();
        System.out.println("使用示例：");
        System.out.println("  生成100道数值范围在10以内的题目：");
        System.out.println("    java Main -n 100 -r 10");
        System.out.println();
        System.out.println("  批改答案：");
        System.out.println("    java Main -e Exercises.txt -a Answers.txt");
        System.out.println();
        System.out.println("文件格式：");
        System.out.println("  题目文件 (Exercises.txt)：");
        System.out.println("    1. 1 + 2 =");
        System.out.println("    2. 3 × 4 =");
        System.out.println("    3. 1'1/2 ÷ 1/2 =");
        System.out.println();
        System.out.println("  答案文件 (Answers.txt)：");
        System.out.println("    1. 3");
        System.out.println("    2. 12");
        System.out.println("    3. 3");
        System.out.println();
        System.out.println("  批改结果 (Grade.txt)：");
        System.out.println("    Correct: 2 (1, 3)");
        System.out.println("    Wrong: 1 (2)");
        System.out.println();
        System.out.println("数值范围说明：");
        System.out.println("  - 自然数范围：0 到 range-1");
        System.out.println("  - 真分数分母范围：2 到 range-1");
        System.out.println("  - 例如：-r 10 表示自然数0-9，分数分母2-9");
        System.out.println();
        System.out.println("题目特性：");
        System.out.println("  ✓ 每道题目运算符不超过3个");
        System.out.println("  ✓ 确保不产生负数结果");
        System.out.println("  ✓ 除法结果保证为真分数");
        System.out.println("  ✓ 题目不重复（考虑交换律）");
        System.out.println("  ✓ 支持一万道题目生成");
        System.out.println("==================================================");
    }

}
