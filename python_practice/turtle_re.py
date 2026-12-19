import turtle
screen = turtle.Screen()
screen.title("My Python Turtle")
t=turtle.Turtle()
t.shape("turtle")  # 将箭头改成海龟
t.speed(5)
t.pensize(3)
t.color("blue")

# 绘制正方形
for i in range(4):
    t.forward(100)
    t.right(90)

# 保持窗口
# turtle.done()

colors = ["red", "blue", "green", "orange", "purple"]

for i in range(100):
    t.color(colors[i % 5])
    t.forward(i * 2)
    t.right(91)

turtle.done()