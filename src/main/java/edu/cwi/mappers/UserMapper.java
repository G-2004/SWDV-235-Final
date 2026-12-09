
package edu.cwi.mappers;

import edu.cwi.models.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {

    @Insert("""
        INSERT INTO users (username, password, email, first_name, last_name)
        VALUES (#{username}, #{password}, #{email}, #{first_name}, #{last_name})
    """)
    void createUser(User user);

}
