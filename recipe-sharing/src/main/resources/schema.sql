CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(30) PRIMARY KEY,
    password VARCHAR(60) NOT NULL,
    name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS recipes (
    id SERIAL PRIMARY KEY,
    username VARCHAR(30) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(100) NOT NULL,
    instructions TEXT NOT NULL,
    photo_path VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS recipe_categories (
    recipe_id INT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    category_id INT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (recipe_id, category_id)
);

-- Data awal kategori untuk memudahkan pengujian tim
INSERT INTO categories (name) VALUES 
('Vegetarian'), ('Pedas'), ('Dessert'), ('Indonesian'), ('Breakfast')
ON CONFLICT (name) DO NOTHING;