# ALTER TABLE users
# ADD CONSTRAINT fk_profile_picture
# FOREIGN KEY (profile_picture_id)
# REFERENCES images(id);

ALTER TABLE users
ADD COLUMN profile_data LONGBLOB,
ADD COLUMN profile_data_type VARCHAR(255);
