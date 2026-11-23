import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { api, Project } from "./api/client";
import i18n from "./i18n";

const SAMPLE_OPENAPI = `openapi: 3.0.3
info:
  title: Sample Pets
  version: 1.0.0
paths:
  /pets:
    get:
      operationId: listPets
      summary: List pets
      responses:
        "200":
          description: ok
          content:
            application/json:
              example:
                - id: 1
                  name: Mira
    post:
      operationId: createPet
      summary: Create pet
      responses:
        "201":
          description: created
          content:
            application/json:
              example:
                id: 2
                name: Nova
  /pets/{id}:
    get:
      operationId: getPet
      summary: Get pet
      responses:
        "200":
          description: ok
          content:
            application/json:
              schema:
                type: object
                properties:
                  id: { type: integer }
                  name: { type: string }
`;

export default function App() {
  const { t } = useTranslation();
  const [projects, setProjects] = useState<Project[]>([]);
  const [selected, setSelected] = useState<Project | null>(null);
  const [name, setName] = useState("Demo API");
  const [description, setDescription] = useState("Local mock project");
  const [apis, setApis] = useState<any[]>([]);
  const [scenarios, setScenarios] = useState<any[]>([]);
  const [logs, setLogs] = useState<any[]>([]);
  const [openapi, setOpenapi] = useState(SAMPLE_OPENAPI);
  const [message, setMessage] = useState("");

  async function refresh() {
    const list = await api.listProjects();
    setProjects(list);
    if (selected) {
      const current = list.find((p) => p.id === selected.id) || list[0] || null;
      setSelected(current);
      if (current) {
        setApis(await api.listApis(current.id));
        setScenarios(await api.listScenarios(current.id));
        setLogs(await api.listLogs(current.id));
      }
    }
  }

  useEffect(() => {
    refresh().catch((e) => setMessage(String(e)));
  }, []);

  async function createProject() {
    const p = await api.createProject({ name, description });
    setSelected(p);
    await refresh();
  }

  async function importSpec() {
    if (!selected) return;
    const result = await api.importOpenApi(selected.id, openapi, true);
    setMessage(`Imported ${result.createdEndpoints} endpoints`);
    setApis(await api.listApis(selected.id));
    setScenarios(await api.listScenarios(selected.id));
  }

  function switchLocale(lng: string) {
    i18n.changeLanguage(lng);
    localStorage.setItem("mf.locale", lng);
  }

  return (
    <div className="app">
      <header className="header">
        <div>
          <div className="brand">{t("appName")}</div>
          <div className="tagline">{t("tagline")}</div>
        </div>
        <div className="row">
          <label className="muted">{t("language")}</label>
          <select
            value={i18n.language}
            onChange={(e) => switchLocale(e.target.value)}
            aria-label={t("language")}
          >
            <option value="en">English</option>
            <option value="zh-CN">简体中文</option>
          </select>
          <button className="secondary" onClick={() => refresh()}>{t("refresh")}</button>
        </div>
      </header>

      <div className="grid">
        <section className="panel">
          <h2>{t("projects")}</h2>
          <div className="row">
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder={t("name")} />
            <input value={description} onChange={(e) => setDescription(e.target.value)} placeholder={t("description")} />
            <button onClick={createProject}>{t("createProject")}</button>
          </div>
          <ul className="list" style={{ marginTop: 12 }}>
            {projects.length === 0 && <li className="muted">{t("empty")}</li>}
            {projects.map((p) => (
              <li
                key={p.id}
                className={selected?.id === p.id ? "active" : ""}
                onClick={async () => {
                  setSelected(p);
                  setApis(await api.listApis(p.id));
                  setScenarios(await api.listScenarios(p.id));
                  setLogs(await api.listLogs(p.id));
                }}
              >
                <strong>{p.name}</strong>
                <div className="muted">{p.description}</div>
              </li>
            ))}
          </ul>
          {selected && (
            <p className="muted">
              {t("mockBase")}: <code>/m/{selected.id}</code>
            </p>
          )}
        </section>

        <section className="panel">
          <h2>{t("importOpenApi")}</h2>
          <textarea rows={14} style={{ width: "100%" }} value={openapi} onChange={(e) => setOpenapi(e.target.value)} />
          <div className="row">
            <button disabled={!selected} onClick={importSpec}>{t("save")}</button>
            {message && <span className="muted">{message}</span>}
          </div>
        </section>
      </div>

      <section className="panel">
        <h2>{t("apis")}</h2>
        <pre>{JSON.stringify(apis, null, 2)}</pre>
      </section>
      <section className="panel">
        <h2>{t("scenarios")}</h2>
        <pre>{JSON.stringify(scenarios, null, 2)}</pre>
      </section>
      <section className="panel">
        <h2>{t("logs")}</h2>
        <pre>{JSON.stringify(logs, null, 2)}</pre>
      </section>
    </div>
  );
}
