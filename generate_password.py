import bcrypt

# 生成BCrypt密码
def generate_bcrypt_password(password):
    salt = bcrypt.gensalt()
    hashed = bcrypt.hashpw(password.encode('utf-8'), salt)
    return hashed.decode('utf-8')

# 测试
test_password = "123456"
hashed_password = generate_bcrypt_password(test_password)
print(f"Original password: {test_password}")
print(f"BCrypt hashed password: {hashed_password}")

# 验证
is_valid = bcrypt.checkpw(test_password.encode('utf-8'), hashed_password.encode('utf-8'))
print(f"Password validation: {is_valid}")