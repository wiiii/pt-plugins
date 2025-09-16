#!/bin/sh
# ./pt-plugins.sh start 启动 stop 停止 restart 重启 status 状态
AppName="pt-plugins.jar"
PROJECT_DIR="/www/wwwroot/pt-plugins"

# JVM参数
JVM_OPTS="-Dname=$AppName -Duser.timezone=Asia/Shanghai -Xms512m -Xmx1024m"

# 项目路径为当前目录
APP_HOME=$(pwd)

# 日志路径（写到项目路径 logs 目录下）
LOG_DIR=$APP_HOME/logs
LOG_PATH=$LOG_DIR/$AppName.log

# 检查日志目录是否存在，不存在则创建
if [ ! -d "$LOG_DIR" ]; then
    mkdir -p $LOG_DIR
fi

if [ "$AppName" = "" ]; then
    echo -e "\033[0;31m 未输入应用名 \033[0m"
    exit 1
fi

# 获取当前进程的 PID（精确匹配 AppName）
get_pid() {
    echo $(ps -eo pid,cmd | grep "[j]ava.*$AppName" | awk '{print $1}')
}

# 启动函数
deploy() {

    # 进入项目目录
    cd "$PROJECT_DIR" || exit 1
    # Step 1: 拉取最新代码
    echo "🚀 正在拉取最新代码..."
    git pull origin dev
    if [ $? -ne 0 ]; then
        echo "❌ 拉取代码失败，请检查 Git 配置。"
        exit 1
    fi

    # 清理 WEB_TARGET_DIR目录
    rm -rf "$WEB_TARGET_DIR/*"
    # 检查删除是否成功
    if [ $? -eq 0 ]; then
        echo "✅ 成功删除 $WEB_TARGET_DIR 目录中的文件。"
    else
        echo "❌ 删除 $WEB_TARGET_DIR 目录中的文件失败。"
    fi

    #    清理前端项目
    cd "$WEB_DIR" || exit 1
    npm run build:prod
    if [ $? -ne 0 ]; then
        echo "❌ 前端打包失败，请检查前端项目配置。"
        exit 1
    fi
    echo "✅ 前端打包完成！"

    cp -r "$WEB_DIR/dist/*" "$WEB_TARGET_DIR/"

    echo "✅ 前端部署完成！"

    # 进入项目目录
    cd "$PROJECT_DIR" || exit 1


    # Step 2: 执行 Maven 构建
    echo "🧹 正在清理项目..."
    mvn clean
    if [ $? -ne 0 ]; then
        echo "❌ Maven 清理失败，请检查 Maven 配置。"
        exit 1
    fi

    echo "📦 正在打包项目..."
    mvn package -DskipTests
    if [ $? -ne 0 ]; then
        echo "❌ Maven 打包失败，请检查代码或 Maven 配置。"
        exit 1
    fi

    echo "✅ Maven 构建完成！"

    # Step 3: 复制打包文件到目标目录
    echo "📂 正在复制打包文件到目标目录..."
    cp "$PROJECT_DIR/pt-plugins/target/$AppName" "$TARGET_DIR/"
    if [ $? -ne 0 ]; then
        echo "❌ 文件复制失败，请检查路径。"
        exit 1
    fi

    # Step 4: 停止旧进程并启动新进程
    echo "🛑 正在重启进程..."
    cd "$TARGET_DIR" || exit 1
    restart
}

# 启动函数
start() {
    PID=$(get_pid)
    if [ ! -z "$PID" ]; then
        echo "$AppName is already running (pid: $PID)..."
    else
        nohup /www/server/java/jdk-21.0.2/bin/java $JVM_OPTS -jar $AppName > $LOG_PATH 2>&1 &
        echo "Start $AppName success. Logs can be found in $LOG_PATH"
    fi
}

# 停止函数
stop() {
    echo "Stop $AppName"
    PID=$(get_pid)
    if [ ! -z "$PID" ]; then
        kill -9 $PID
        echo "Stopping $AppName (pid: $PID)..."
        while [ ! -z "$(get_pid)" ]; do
            sleep 1
        done
        echo "$AppName stopped."
    else
        echo "$AppName is not running."
    fi
}

# 重启函数
restart() {
    stop
    sleep 2
    start
}

# 状态检查函数
status() {
    PID=$(get_pid)
    if [ ! -z "$PID" ]; then
        echo "$AppName is running (pid: $PID)..."
    else
        echo "$AppName is not running..."
    fi
}

# 操作分支
case $1 in
    start)
        start
        ;;
    stop)
        stop
        ;;
    restart)
        restart
        ;;
    deploy)
        deploy
        ;;
    status)
        status
        ;;
    *)
        echo -e "\033[0;31m 无效的操作名 \033[0m  \033[0;34m {start|stop|restart|deploy|status} \033[0m"
        exit 1
        ;;
esac
