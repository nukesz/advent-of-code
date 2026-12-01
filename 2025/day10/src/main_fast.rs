use std::{collections::HashSet, fs, iter};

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

fn eval(next_state: &mut String, wirings: &Vec<Vec<i32>>) -> String {
    for w in wirings {
        for n in w {
            let index = *n as usize;
            let mut c = next_state.chars().nth(index).unwrap();
            if c == '.' {
                next_state.replace_range(index..index + 1, "#");
            }
            if c == '#' {
                next_state.replace_range(index..index + 1, ".");
            }
        }
    }
    next_state.clone()
}

// Result: [1, [1,2], [1,2,5]]
// Current: [1, 2]
// Nums: [1,2,5]
// Num: 3

fn combinations(nums: &Vec<Vec<i32>>) -> Vec<Vec<Vec<i32>>> {
    let mut result = Vec::new();
    let mut current = Vec::new();
    backtrack(nums, 0, &mut current, &mut result);
    result
}

fn backtrack(
    nums: &Vec<Vec<i32>>,
    start: usize,
    current: &mut Vec<Vec<i32>>,
    result: &mut Vec<Vec<Vec<i32>>>,
) {
    if current.len() == 7 {
        return;
    }

    if !current.is_empty() {
        result.push(current.clone());
    }

    for i in start..nums.len() {
        current.push(nums[i].clone());
        backtrack(nums, i, current, result);
        current.pop();
    }
}

// a1, b1, b2, c1, d1, d2, e1, e2, f1, f2
// e1 + f1 = 3
//
//
// f(0,2) + f(0,1) = 3  -> 1, 2 or 2, 1 (2 combinations)
// f(1,3) + f(0,1) = 5  -> 1-4, 2,3, 3-2, 4-1 (4)
// f(2) + f(2,3) + f(0,2) = 4 (0, 1, 3)
// f(3) + f(1,3) + f(2,3) = 7

// f(0,2) = 1
// f(0,1) = 2
// f(1,3) = 3
//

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
        let joltage = parsed[parsed.len() - 1];
        println!("{:?} - {:?} - {:?}", light, wirings, joltage);

        let mut current_state = ".".repeat(light.len());

        let mut all = combinations(&wirings);
        // all.sort_by(|w1, w2| w1.len().cmp(&w2.len()));
        all.sort_by_key(|w| w.len());

        for c in all {
            let state = eval(&mut current_state.clone(), &c);
            println!("C is {:?}, length of c {}", c, c.len());
            if state == light {
                println!("Shortest: {}", c.len());
                result += c.len();
                break;
            }
        }
    }
    // 6507 too high
    // 532 correct
    println!("Result {}", result);
}
