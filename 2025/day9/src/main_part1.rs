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

fn main() {
    let input = fs::read_to_string("input.txt").expect("Invalid input file");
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

    let mut max_size = 0;
    for i in 0..red_tiles.len() {
        for j in 0..red_tiles.len() {
            let current_size = size(&red_tiles[i], &red_tiles[j]);
            if current_size > max_size {
                max_size = current_size;
            }
        }
    }

    // 4748847323 too low
    println!("Result {max_size}");
}
