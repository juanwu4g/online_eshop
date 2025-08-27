// MongoDB initialization script for Item service

// Connect to the items database
db = db.getSiblingDB('eshop_items');

// Create the items collection with validation schema
db.createCollection("items", {
    validator: {
        $jsonSchema: {
            bsonType: "object",
            required: ["name", "upc", "price", "stock"],
            properties: {
                name: {
                    bsonType: "string",
                    description: "Product name is required and must be a string"
                },
                upc: {
                    bsonType: "string",
                    description: "UPC code is required and must be a string"
                },
                price: {
                    bsonType: "decimal",
                    minimum: 0,
                    description: "Price must be a non-negative decimal"
                },
                images: {
                    bsonType: "array",
                    items: {
                        bsonType: "string"
                    },
                    description: "Images must be an array of strings"
                },
                specs: {
                    bsonType: "object",
                    description: "Product specifications as flexible object"
                },
                stock: {
                    bsonType: "int",
                    minimum: 0,
                    description: "Stock must be a non-negative integer"
                },
                version: {
                    bsonType: "int",
                    minimum: 1,
                    description: "Version for optimistic locking"
                }
            }
        }
    }
});

// Create indexes for better query performance
db.items.createIndex({ "upc": 1 }, { unique: true });
db.items.createIndex({ "name": "text" });
db.items.createIndex({ "price": 1 });
db.items.createIndex({ "stock": 1 });

// Insert sample items
db.items.insertMany([
    {
        name: "Apple iPhone 15",
        upc: "194253818007",
        price: NumberDecimal("999.00"),
        images: [
            "https://example.com/iphone15-1.jpg",
            "https://example.com/iphone15-2.jpg"
        ],
        specs: {
            color: "Natural Titanium",
            storage: "128GB",
            screen: "6.1-inch Super Retina XDR",
            chipset: "A17 Pro"
        },
        stock: 50,
        version: 1
    },
    {
        name: "Samsung Galaxy S24",
        upc: "887276782508",
        price: NumberDecimal("899.00"),
        images: [
            "https://example.com/galaxy-s24-1.jpg",
            "https://example.com/galaxy-s24-2.jpg"
        ],
        specs: {
            color: "Phantom Black",
            storage: "128GB",
            screen: "6.2-inch Dynamic AMOLED 2X",
            chipset: "Snapdragon 8 Gen 3"
        },
        stock: 35,
        version: 1
    },
    {
        name: "Apple Watch Series 9",
        upc: "195949654572",
        price: NumberDecimal("399.00"),
        images: [
            "https://example.com/watch-s9-1.jpg",
            "https://example.com/watch-s9-2.jpg"
        ],
        specs: {
            color: "Midnight",
            size: "45mm",
            material: "Aluminum",
            connectivity: "GPS + Cellular"
        },
        stock: 25,
        version: 1
    },
    {
        name: "Sony WH-1000XM5",
        upc: "027242925533",
        price: NumberDecimal("349.00"),
        images: [
            "https://example.com/sony-wh1000xm5-1.jpg"
        ],
        specs: {
            color: "Black",
            type: "Over-ear",
            features: ["Active Noise Canceling", "Bluetooth 5.2", "30h Battery"]
        },
        stock: 15,
        version: 1
    },
    {
        name: "MacBook Air M2",
        upc: "194253632474",
        price: NumberDecimal("1199.00"),
        images: [
            "https://example.com/macbook-air-m2-1.jpg",
            "https://example.com/macbook-air-m2-2.jpg"
        ],
        specs: {
            color: "Space Gray",
            processor: "Apple M2 chip",
            memory: "8GB",
            storage: "256GB SSD",
            screen: "13.6-inch Liquid Retina"
        },
        stock: 12,
        version: 1
    }
]);

print("MongoDB initialization completed - Items collection created with sample data");