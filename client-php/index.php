<?php
$translation = "";
$error = "";
$text = isset($_POST["text"]) ? $_POST["text"] : "";

if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $url = "http://localhost:8080/server-1.0-SNAPSHOT/restapi/translator/translate";
    $password = isset($_POST["password"]) ? $_POST["password"] : "";

    $options = array("http" => array(
        "method" => "POST",
        "header" => "Content-Type: application/json\r\n" .
                    "Authorization: Basic " . base64_encode("translator:" . $password) . "\r\n",
        "content" => json_encode(array("text" => $text)),
        "timeout" => 60,
        "ignore_errors" => true
    ));
    $response = @file_get_contents($url, false, stream_context_create($options));

    if ($response === false) {
        $error = "Server unreachable";
    } else {
        $status = 0;
        if (isset($http_response_header[0]) &&
            preg_match('#HTTP/\S+\s+(\d+)#', $http_response_header[0], $m)) {
            $status = (int) $m[1];
        }
        if ($status !== 200) {
            $error = "Error " . $status;
        } else {
            $data = json_decode($response, true);
            $translation = isset($data["translation"]) ? $data["translation"] : "";
        }
    }
}
?>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Darija Translator (PHP client)</title>
</head>
<body>
    <h2>Darija Translator</h2>
    <form method="post">
        <p><textarea name="text" rows="4" cols="50" placeholder="Text to translate"><?php echo htmlspecialchars($text); ?></textarea></p>
        <p><input type="password" name="password" placeholder="Password"></p>
        <p><button type="submit">Translate</button></p>
    </form>
    <?php if ($error) { ?>
        <p style="color:red"><?php echo htmlspecialchars($error); ?></p>
    <?php } ?>
    <?php if ($translation) { ?>
        <p dir="rtl" style="font-size:20px"><?php echo htmlspecialchars($translation); ?></p>
    <?php } ?>
</body>
</html>