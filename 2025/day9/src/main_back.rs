use std::fs;

#[derive(Debug)]
struct Tile {
    x: i64,
    y: i64,
}

impl Tile {
    fn new(x: i64, y: i64) -> Tile {
        Tile { x, y }
    }
}

fn size(a: &Tile, b: &Tile) -> i64 {
    let width = (a.x - b.x + 1).abs();
    let height = (a.y - b.y + 1).abs();
    width * height
}

fn is_valid_rect(a: &Tile, b: &Tile) -> bool {
    // for each a, find all red values on the same line
    // that will be our potential width (it gives our (x1, x2))
    //
    // for each (x1, x2), find all red tiles which is same either with
    //
    // a and b is valid if:
    // - a.x >
    //
    //
    // for each line, we need a start and end, and then we go through each
    //
    b.x >= a.x && b.y >= a.y
}

fn main() {
    let input = fs::read_to_string("input_small.txt").expect("Invalid input file");
    let lines: Vec<&str> = input.split("\n").collect();
    let mut red_tiles: Vec<Tile> = vec![];
    for line in lines {
        if line.is_empty() {
            break;
        }
        println!("{line}");
        let coordinates: Vec<i64> = line.split(",").map(|p| p.parse::<i64>().unwrap()).collect();
        red_tiles.push(Tile::new(coordinates[0], coordinates[1]));
    }
    println!("Number of tiles {}", red_tiles.len());

    // Elindulok jobbra, amikor az elso lefele jon, akkor elertem a max-et rr

    let mut max_size = 0;
    for i in 0..red_tiles.len() {
        let a = &red_tiles[i];
        println!("Testing {:?}", a);
        let mut max_x = 1;
        let mut max_y = 1;
        let mut found_x = false;
        let mut found_y = false;
        let mut prev = &red_tiles[i];
        for j in 0..red_tiles.len() {
            let b = &red_tiles[j];
            println!("B againts {:?}", b);
            if b.y <= a.y && b.x >= a.x && b.x > max_x {
                max_x = b.x;
                found_x = true;
            }

            if !found_x && b.y > prev.y && prev.y == a.y {
                // new line
                max_x = prev.x;
                found_x = true;
            }
            if !found_y && b.y > prev.y && b.x > a.x {
                max_y = prev.y;
                found_y = true;
            }
            prev = b;
            if found_x && found_y {
                break;
            }
        }
        if !found_x {
            max_x = a.x;
        }
        if !found_y {
            max_y = a.y;
        }
        let current_size = size(a, &Tile::new(max_x, max_y));
        println!(
            "For ({}, {}), the max size is ({max_x}, {max_y}), size is {current_size}",
            a.x, a.y
        );
        if current_size > max_size {
            max_size = current_size;
        }
    }

    // 4748709480 too high
    // 3098885790 too high
    // 7001666576
    println!("Result {max_size}");
}
