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

#[derive(Debug, Clone)]
enum TileType {
    Empty,
    Red,
    Green,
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

    //
    fn contains_y(a: &Tile, b: &Tile, t: &Tile) -> bool {
        ((a.y <= t.y && b.y > t.y) || (b.y <= t.y && a.y > t.y))
    }

    fn contains_x(a: &Tile, b: &Tile, tile: &Tile) -> bool {
        ((a.x <= tile.x && b.x > tile.x) ||
        (b.x <= tile.x && a.x > tile.x)) && // Reverse order
        // It's below
        a.y > tile.y
    }

    fn is_between_h(a: &Tile, b: &Tile, t: &Tile) -> bool {
        a.x < t.x && t.x < b.x
    }

    fn is_between_v(a: &Tile, b: &Tile, t: &Tile) -> bool {
        a.y < t.y && t.y < b.y
    }

    fn is_between_inclusive_h(a: &Tile, b: &Tile, w1: &Tile, w2: &Tile) -> bool {
        // Full contains
        if a.x <= w1.x && w2.x <= b.x {
            return true;
        }
        // Left contains
        if w1.x <= a.x && a.x < w2.x {
            return true;
        }
        // Right contains
        if w1.x < b.x && b.x <= w2.x {
            return true;
        }
        false
    }

    fn is_between_inclusive_y(a: &Tile, b: &Tile, w1: &Tile, w2: &Tile) -> bool {
        // Full contains
        if a.y <= w1.y && w2.y <= b.y {
            return true;
        }
        // Left contains
        if w1.y <= a.y && a.y < w2.y {
            return true;
        }
        // Right contains
        if w1.y < b.y && b.y <= w2.y {
            return true;
        }
        false
    }

    fn is_wall_between(from: &Tile, to: &Tile, wall: &Wall, tiles: &Vec<Tile>) -> bool {
        let mut w1 = &tiles[wall.a_id];
        let mut w2 = &tiles[wall.b_id];
        let mut a = from;
        let mut b = to;
        if a.y > b.y {
            // Let's ignore the reverse order
            return true;
        }

        // Now we should have "A" on the top, and "B" on the bottom

        // Testing Tile { x: 6, y: 5 } and Tile { x: 11, y: 15 }
        //Wall is between (4, 12) and (6, 12) [H]

        // TODO Not correct:
        // - the wall can start before the A
        // - the wall can end after the B
        if a.x < b.x {
            if Wall::is_vertical(w1, w2) {
                // Make sure w1 is on top
                if w1.y > w2.y {
                    let temp = w1;
                    w1 = w2;
                    w2 = temp;
                }
                Wall::is_between_h(a, b, w1) && Wall::is_between_inclusive_y(a, b, w1, w2) // w1.x == w2.x
            } else {
                // Make sure w1 is on the left
                if w1.x > w2.x {
                    let temp = w1;
                    w1 = w2;
                    w2 = temp;
                }
                Wall::is_between_v(a, b, w1) && Wall::is_between_inclusive_h(a, b, w1, w2)
            }
        } else {
            if Wall::is_vertical(w1, w2) {
                // Make sure w1 is on top
                if w1.y > w2.y {
                    let temp = w1;
                    w1 = w2;
                    w2 = temp;
                }
                Wall::is_between_h(b, a, w1) && Wall::is_between_inclusive_y(a, b, w1, w2)
            } else {
                // Make sure w1 is on the left
                if w1.x > w2.x {
                    let temp = w1;
                    w1 = w2;
                    w2 = temp;
                }
                Wall::is_between_v(a, b, w1) && Wall::is_between_inclusive_h(b, a, w1, w2)
            }
        }
    }

    fn is_tile_between(a: &Tile, b: &Tile, tile: &Tile) -> bool {
        let a_top = a.y < b.y;
        let a_left = a.x < b.x;
        let mut between = if a_top {
            a.y < tile.y && tile.y < b.y
        } else {
            b.y < tile.y && tile.y < a.y
        };

        between
            && if a_left {
                a.x < tile.x && tile.x < b.x
            } else {
                b.x < tile.x && tile.x < a.x
            }
    }
}

fn size(a: &Tile, b: &Tile) -> i64 {
    let width = (a.x - b.x).abs() + 1;
    let height = (a.y - b.y).abs() + 1;
    width * height
}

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
    // connect the last with the first with a wall
    walls.push(Wall::new(red_tiles.len() - 1, 0));

    for wall in walls.iter() {
        let a = &red_tiles[wall.a_id];
        let b = &red_tiles[wall.b_id];
        let direction_char = if Wall::is_horizontal(a, b) { "H" } else { "V" };
        println!(
            "Wall is between ({}, {}) and ({}, {}) [{}]",
            a.x, a.y, b.x, b.y, direction_char
        );
    }

    for i in 0..red_tiles.len() {
        let from = &red_tiles[i];
        for j in 0..red_tiles.len() {
            let to = &red_tiles[j];
            let print = if from.x == 6 && from.y == 5 {
                true
            } else {
                false
            };

            if print {
                println!("Testing {:?} and {:?}", from, to);
            }
            // if there is any wall between, then break
            let mut has_wall_between = false;
            for wall in walls.iter() {
                let is_wall_between = Wall::is_wall_between(from, to, wall, &red_tiles);
                if is_wall_between {
                    has_wall_between = true;
                    if print {
                        let a = &red_tiles[wall.a_id];
                        let b = &red_tiles[wall.b_id];
                        let direction_char = if Wall::is_horizontal(a, b) { "H" } else { "V" };
                        println!(
                            "Wall is between ({}, {}) and ({}, {}) [{}]",
                            a.x, a.y, b.x, b.y, direction_char
                        );
                    }
                    break;
                }
            }
            if !has_wall_between {
                let current_size = size(from, to);
                if print {
                    println!("No wall between, size is {current_size}");
                }
                if current_size > max_size {
                    max_size = current_size;
                }
            } else {
                if print {
                    println!("There is a wall between!");
                }
            }
        }
    }

    // 4748709480 too high
    // 3098885790 too high
    // 4614832990 too high
    // 4683582982 not correct
    // 1288306560 not correct
    // 1708880105 not correct
    // 1550760868 correct!
    // 2771169000 not correct
    println!("Result {max_size}");
}
