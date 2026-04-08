-- psql -d hotelio -U hotelio

INSERT INTO hotel (id, city, rating, description, operational, fully_booked) VALUES
    ('test-hotel-1', 'Moscow',      4.5, 'Test hotel 1 in Moscow',      true,  false),
    ('test-hotel-2', 'Saint Petersburg', 4.8, 'Test hotel 2 in Saint Petersburg', true, false),
    ('test-hotel-3', 'Kazan',       3.9, 'Test hotel 3 in Kazan',       true,  true),
    ('test-hotel-4', 'Sochi',       4.2, 'Test hotel 4 in Sochi',       false, false)
ON CONFLICT (id) DO NOTHING;
