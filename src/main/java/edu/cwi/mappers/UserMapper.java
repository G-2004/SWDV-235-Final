
package edu.cwi.mappers;

import edu.cwi.models.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Insert("""
        INSERT INTO users (username, password, email, first_name, last_name)
        VALUES (#{username}, #{password}, #{email}, #{first_name}, #{last_name})
    """)
    void createUser(User user);

    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM users WHERE user_id = #{user_id}")
    User findById(int user_id);

}
