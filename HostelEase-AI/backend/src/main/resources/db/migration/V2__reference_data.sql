INSERT INTO hostels (name, address) VALUES
 ('Aryabhatta Hall', 'North Campus'),
 ('Kalpana Hall', 'South Campus');
INSERT INTO rooms (hostel_id, room_number, capacity)
 SELECT h.id, r.n, 2 FROM hostels h
 JOIN (SELECT '101' n UNION SELECT '102' UNION SELECT '201' UNION SELECT '202') r;
INSERT INTO announcements (title, body) VALUES
 ('Welcome to HostelEase AI', 'Submit complaints and track their progress here.'),
 ('Scheduled water-tank cleaning', 'Water supply may be interrupted Sunday 10:00-13:00.');
