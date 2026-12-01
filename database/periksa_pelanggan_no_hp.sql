SELECT id, nama, no_hp
FROM pelanggan
WHERE no_hp IS NULL
   OR no_hp !~ '^[0-9]{10,15}$'
ORDER BY id;
