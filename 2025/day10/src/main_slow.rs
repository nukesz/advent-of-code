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

fn find(
    sequence: &mut String,
    current_state: &mut String,
    light: &str,
    map: &mut HashSet<Vec<i32>>,
    prev_wiring: Vec<i32>,
    wirings: &Vec<Vec<i32>>,
    best_level: &mut i32,
    level: i32,
    levels: &mut Vec<i32>,
) {
    if *best_level != 0 && level > *best_level {
        if DEBUG {
            println!("Branch is too long, no need to analyse");
        }
    } else if current_state == light {
        if DEBUG {
            println!("found it at level {}", level);
        }
        *best_level = level;
        levels.push(level);
    } else {
        // the problem is that we should also check the state
        // let t = (prev_wiring.clone(), current_state.clone());

        if DEBUG {
            println!(
                "{}. {:?} -> {:?} (path: {:?}",
                level, current_state, prev_wiring, sequence
            );
        }
        // Update to we have seen this, but on which level
        if map.contains(&prev_wiring) {
            if DEBUG {
                println!("We have try this before, abort!");
            }
            return;
        }

        let next_level = level + 1;
        for w in wirings {
            let mut current_sequence = sequence.clone();
            current_sequence.push_str(&format!("{:?}", w));
            let mut next_state = current_state.clone();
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
            let mut new_map = map.clone();
            new_map.insert(prev_wiring.clone());
            find(
                &mut current_sequence,
                &mut next_state,
                light,
                &mut new_map,
                w.clone(),
                wirings,
                best_level,
                next_level,
                levels,
            );
        }
    }
}

fn main() {
    let input = fs::read_to_string("input.txt").expect("Invalid input file");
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

        let mut map: HashSet<Vec<i32>> = HashSet::new();
        let mut levels: Vec<i32> = vec![];
        let mut sequence = String::from("");
        let mut best_level = 0;
        find(
            &mut sequence,
            &mut current_state,
            light,
            &mut map,
            Vec::new(),
            &wirings,
            &mut best_level,
            0,
            &mut levels,
        );
        let smallest = levels.iter().min().unwrap();
        println!("smallest {smallest}");
        result += smallest;
    }
    // 6507 too high
    println!("Result {}", result);
}
