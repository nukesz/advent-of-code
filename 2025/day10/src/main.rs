use std::{collections::HashSet, fs};

#[derive(Debug)]
struct Machine {
    x: i64,
    y: i64,
}

impl Machine {
    fn new(x: i64, y: i64) -> Machine {
        Machine { x, y }
    }
}

fn extract_groups(s: &str) -> Vec<&str> {
    let mut result = Vec::new();
    let mut start: Option<usize> = None;

    for (i, c) in s.char_indices() {
        match c {
            '[' | '(' | '{' => start = Some(i),

            ']' | ')' | '}' => {
                if let Some(st) = start {
                    result.push(&s[st + 1..i]);
                    start = None;
                }
            }

            _ => {}
        }
    }

    result
}

const DEBUG: bool = true;

// Given this [.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
// Give me all the lists between (max of {3,5,4,7} and sum {3,5,4,7}) ==> 7 and 19
// The list should contain: three 0s, five 1s and four 2s and seven 3s
// ==> oh, it should contain 19 numbers

// (1, 3) 5szor => {3, 0, 4, 2}
// (0, 2) 3szor => {0, 0, 1, 2}
// (2, 3) 1szer => {0, 0, 0, 1}
// 3      1szer => {0, 0, 0, 0}
//
// (2, 3) 4szer => {3, 5, 0, 3}
// (1, 3) 3szor => {3, 2, 0, 0}
// (0, 1) 2szor => {1, 0, 0, 0}
// ---

fn find(
    joltage: &mut Vec<i32>,
    current_wirings: &mut Vec<Vec<i32>>,
    wirings: &Vec<Vec<i32>>,
    best_level: &mut i32,
    level: i32,
    levels: &mut Vec<i32>,
) {
    println!("Joltage: {:?}", joltage);
    if *best_level != 0 && level > *best_level {
        if DEBUG {
            println!(
                "Branch is too long, no need to analyse (level == {}, best == {}",
                level, best_level
            );
        }
    } else if joltage.iter().any(|n| *n < 0) {
        println!("Not valid sequence, return");
    } else if joltage.iter().all(|n| *n == 0) {
        if DEBUG {
            println!("found it at level {}", level);
        }
        *best_level = level;
        levels.push(level);
    } else {
        let next_level = level + 1;
        for w in wirings {
            let mut current_joltage = joltage.clone();
            for n in w {
                let index = *n as usize;
                current_joltage[index] -= 1;
            }
            let mut current_wirings = current_wirings.clone();
            find(
                &mut current_joltage,
                &mut current_wirings,
                wirings,
                best_level,
                next_level,
                levels,
            );
        }
    }
}

fn main() {
    let input = fs::read_to_string("input_small.txt").expect("Invalid input file");
    // let input = fs::read_to_string("input_small.txt").expect("Invalid input file");
    let lines: Vec<&str> = input.split("\n").collect();
    let mut machines: Vec<Machine> = vec![];
    let mut result = 0;
    for line in lines {
        if line.is_empty() {
            break;
        }
        // println!("{line}");
        let parsed = extract_groups(line);
        let light = parsed[0];
        let mut wirings = vec![];
        for i in 1..parsed.len() - 1 {
            let w: Vec<i32> = parsed[i].split(",").map(|n| n.parse().unwrap()).collect();
            wirings.push(w);
        }
        let mut joltage = parsed[parsed.len() - 1]
            .split(",")
            .map(|n| n.parse().unwrap())
            .collect();
        println!("{:?} - {:?} - {:?}", light, wirings, joltage);

        let mut current_state = ".".repeat(light.len());

        let mut current_wirings = vec![];
        let mut best_level = 0;
        let mut levels = vec![];
        find(
            &mut joltage,
            &mut current_wirings,
            &wirings,
            &mut best_level,
            0,
            &mut levels,
        );
        println!("smallest {best_level}");
        result += best_level;
    }
    // 6507 too high
    println!("Result {}", result);
}
