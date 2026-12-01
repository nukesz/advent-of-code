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

struct Wall {
    a_id: usize,
    b_id: usize,
}

impl Wall {
    fn new(a_id: usize, b_id: usize) -> Wall {
        Wall { a_id, b_id }
    }

    fn is_vertical(a: &Tile, b: &Tile) -> bool {
        a.x == b.x
    }

    fn is_horizontal(a: &Tile, b: &Tile) -> bool {
        a.y == b.y
    }

    fn contains_y(a: &Tile, b: &Tile, tile: &Tile) -> bool {
        ((a.y <= tile.y && b.y > tile.y) ||
        (b.y <= tile.y && a.y > tile.y)) &&
        // It's on the right
        a.x > tile.x
    }

    fn contains_x(a: &Tile, b: &Tile, tile: &Tile) -> bool {
        ((a.x <= tile.x && b.x > tile.x) ||
        (b.x <= tile.x && a.x > tile.x)) && // Reverse order
        // It's below
        a.y > tile.y
    }
}

fn size(a: &Tile, b: &Tile) -> i64 {
    let width = (a.x - b.x + 1).abs();
    let height = (a.y - b.y + 1).abs();
    width * height
}

const RED_TILE: i64 = 1;
const GREEN_TILE: i64 = 2;

fn main() {
    // let input = fs::read_to_string("input_small.txt").expect("Invalid input file");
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

    let mut walls: Vec<Wall> = vec![];
    for i in 1..red_tiles.len() {
        walls.push(Wall::new(i - 1, i));
    }

    for wall in walls.iter() {
        let a = &red_tiles[wall.a_id];
        let b = &red_tiles[wall.b_id];
        let direction_char = if Wall::is_horizontal(a, b) { "H" } else { "V" };
        println!(
            "Wall is between ({}, {}) and ({}, {}) [{}]",
            a.x, a.y, b.x, b.y, direction_char
        );
    }

    for tile in red_tiles.iter() {
        // Top wall is the tile.y
        // Bottom wall is the tile.x
        //
        // Let's find the first Vertical line on the right
        // We need a wall that inclusive on the top, and exlusive on the bottom [)

        let mut closest_x = 100_000;
        for wall in walls.iter() {
            let a = &red_tiles[wall.a_id];
            let b = &red_tiles[wall.b_id];
            if Wall::is_vertical(a, b) && Wall::contains_y(a, b, tile) {
                //println!(
                //    "For tile ({:?}), has a vertical wall: ({:?}) ({:?})",
                //    &tile, a, b
                //);
                if a.x < closest_x {
                    closest_x = a.x;
                }
            }
        }
        if closest_x != 100_000 {
            println!("For tile ({:?}) the closest wall X: {}", &tile, closest_x);
        } else {
            println!("For tile ({:?}) no wall on the right", &tile);
        }
        //
        //
        // Let's find the first Horizontal line on the bottom
        let mut closest_y = 100_000;
        for wall in walls.iter() {
            // println!("Testing wall: {} {}", wall.a_id, wall.b_id);
            let a = &red_tiles[wall.a_id];
            let b = &red_tiles[wall.b_id];
            if Wall::is_horizontal(a, b) && Wall::contains_x(a, b, tile) {
                println!(
                    "For tile ({:?}), has a horizontal wall: ({:?}) ({:?})",
                    &tile, a, b
                );
                if a.y < closest_y {
                    closest_y = a.y;
                }
            }
        }
        if closest_y != 100_000 {
            println!("For tile ({:?}) the closest wall Y: {}", &tile, closest_y);
        } else {
            println!("For tile ({:?}) no wall on the bottom", &tile);
        }

        if closest_x != 100_000 && closest_y != 100_000 {
            // Potentional rectangle
            for p_tile in red_tiles.iter() {
                if p_tile.x > tile.x
                    && p_tile.y > tile.y
                    && p_tile.x <= closest_x
                    && p_tile.y <= closest_y
                {
                    let current_size = size(&p_tile, &tile);
                    println!("Size is {current_size}");
                    if current_size > max_size {
                        max_size = current_size;
                    }
                }
            }
        }
    }

    // 4748709480 too high
    // 3098885790 too high
    // 4614832990 too high
    // 1288306560
    println!("Result {max_size}");
}
